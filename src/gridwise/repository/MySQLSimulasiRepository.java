package gridwise.repository;

import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.CatatanSimulasi;
import gridwise.model.Simulasi;
import gridwise.model.SkenarioCuaca;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Implementasi MySQL untuk menyimpan dan memuat riwayat simulasi beserta catatan per jam.
 */
public class MySQLSimulasiRepository implements SimulasiRepository {
    private final KoneksiDatabase koneksi;

    public MySQLSimulasiRepository(KoneksiDatabase koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public void simpan(Simulasi s) throws PenyimpananException {
        String sqlSimulasi = """
            INSERT INTO simulasi (waktu_mulai, durasi_jam, skenario, level_awal_baterai)
            VALUES (?, ?, ?, ?)
            """;
        String sqlCatatan = """
            INSERT INTO catatan_simulasi (
                simulasi_id, jam_ke, total_produksi, total_konsumsi,
                level_baterai, energi_cadangan, energi_terbuang,
                baterai_minimum, beban_diputus
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                int simulasiId;
                try (PreparedStatement ps = conn.prepareStatement(
                        sqlSimulasi, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, s.getWaktuMulai().toString());
                    ps.setInt(2, s.getDurasiJam());
                    ps.setString(3, s.getSkenario().getNama());
                    ps.setDouble(4, s.getLevelAwalBaterai());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            simulasiId = keys.getInt(1);
                            s.setId(simulasiId);
                        } else {
                            throw new SQLException("Gagal mendapatkan ID simulasi baru.");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlCatatan)) {
                    for (CatatanSimulasi c : s.getDaftarCatatan()) {
                        ps.setInt(1, simulasiId);
                        ps.setInt(2, c.getJamKe());
                        ps.setDouble(3, c.getTotalProduksi());
                        ps.setDouble(4, c.getTotalKonsumsi());
                        ps.setDouble(5, c.getLevelBaterai());
                        ps.setDouble(6, c.getEnergiCadangan());
                        ps.setDouble(7, c.getEnergiTerbuang());
                        ps.setInt(8, c.isBateraiMinimum() ? 1 : 0);
                        ps.setString(9, String.join(", ", c.getBebanDiputus()));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan hasil simulasi ke MySQL.", e);
        }
    }

    @Override
    public List<Simulasi> ambilSemua() throws PenyimpananException {
        List<Simulasi> daftar = new ArrayList<>();
        String sql = "SELECT id, waktu_mulai, durasi_jam, skenario, level_awal_baterai FROM simulasi ORDER BY id DESC";

        try (Connection conn = koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                LocalDateTime waktu = LocalDateTime.parse(rs.getString("waktu_mulai"));
                int durasi = rs.getInt("durasi_jam");
                SkenarioCuaca sc = SkenarioCuaca.cariByNama(rs.getString("skenario"));
                double levelAwal = rs.getDouble("level_awal_baterai");
                List<CatatanSimulasi> catatan = muatCatatanSimulasi(conn, id);

                daftar.add(new Simulasi(id, waktu, durasi, sc, levelAwal, catatan));
            }
            return daftar;
        } catch (SQLException | ValidasiException e) {
            throw new PenyimpananException("Gagal memuat daftar riwayat simulasi dari MySQL.", e);
        }
    }

    @Override
    public Simulasi cariById(int id) throws PenyimpananException {
        String sql = "SELECT id, waktu_mulai, durasi_jam, skenario, level_awal_baterai FROM simulasi WHERE id = ?";

        try (Connection conn = koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LocalDateTime waktu = LocalDateTime.parse(rs.getString("waktu_mulai"));
                    int durasi = rs.getInt("durasi_jam");
                    SkenarioCuaca sc = SkenarioCuaca.cariByNama(rs.getString("skenario"));
                    double levelAwal = rs.getDouble("level_awal_baterai");
                    List<CatatanSimulasi> catatan = muatCatatanSimulasi(conn, id);

                    return new Simulasi(id, waktu, durasi, sc, levelAwal, catatan);
                }
            }
            return null;
        } catch (SQLException | ValidasiException e) {
            throw new PenyimpananException("Gagal memuat detail simulasi ID #" + id, e);
        }
    }

    private List<CatatanSimulasi> muatCatatanSimulasi(Connection conn, int simulasiId) throws SQLException {
        List<CatatanSimulasi> hasil = new ArrayList<>();
        String sql = """
            SELECT jam_ke, total_produksi, total_konsumsi, level_baterai,
                   energi_cadangan, energi_terbuang, baterai_minimum, beban_diputus
            FROM catatan_simulasi
            WHERE simulasi_id = ?
            ORDER BY jam_ke ASC
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, simulasiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String teksDiputus = rs.getString("beban_diputus");
                    List<String> listDiputus = (teksDiputus == null || teksDiputus.trim().isEmpty())
                            ? Collections.emptyList()
                            : Arrays.asList(teksDiputus.split("\\s*,\\s*"));

                    hasil.add(new CatatanSimulasi(
                            rs.getInt("jam_ke"),
                            rs.getDouble("total_produksi"),
                            rs.getDouble("total_konsumsi"),
                            rs.getDouble("level_baterai"),
                            rs.getDouble("energi_cadangan"),
                            rs.getDouble("energi_terbuang"),
                            listDiputus,
                            rs.getInt("baterai_minimum") == 1
                    ));
                }
            }
        }
        return hasil;
    }
}