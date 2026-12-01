package gridwise.repository;

import gridwise.exception.PenyimpananException;
import gridwise.exception.ValidasiException;
import gridwise.model.Baterai;
import gridwise.model.Beban;
import gridwise.model.Genset;
import gridwise.model.Microgrid;
import gridwise.model.PLN;
import gridwise.model.PanelSurya;
import gridwise.model.StatusSumber;
import gridwise.model.SumberCadangan;
import gridwise.model.SumberEnergi;
import gridwise.model.TurbinAngin;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

/**
 * Implementasi MySQL untuk menyimpan dan memuat konfigurasi microgrid dalam satu transaksi.
 */
public class MySQLMicrogridRepository implements MicrogridRepository {
    private static final int DEFAULT_MICROGRID_ID = 1;
    private final KoneksiDatabase koneksi;

    public MySQLMicrogridRepository(KoneksiDatabase koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public Microgrid muat() throws PenyimpananException {
        try (Connection conn = koneksi.getKoneksi()) {
            String namaMg = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT nama FROM microgrid WHERE id = ?")) {
                ps.setInt(1, DEFAULT_MICROGRID_ID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        namaMg = rs.getString("nama");
                    }
                }
            }

            if (namaMg == null) {
                Microgrid bawaan = buatKonfigurasiAwal();
                simpan(bawaan);
                return bawaan;
            }

            Baterai baterai = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT kapasitas, level_awal FROM baterai WHERE microgrid_id = ?")) {
                ps.setInt(1, DEFAULT_MICROGRID_ID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        baterai = new Baterai(rs.getDouble("kapasitas"), rs.getDouble("level_awal"));
                    }
                }
            }
            if (baterai == null) {
                baterai = new Baterai(40.0, 24.0);
            }

            Microgrid mg = new Microgrid(namaMg, baterai);

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT jenis, nama, kapasitas_maks, status, urutan_prioritas FROM sumber_energi WHERE microgrid_id = ? ORDER BY id ASC")) {
                ps.setInt(1, DEFAULT_MICROGRID_ID);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String jenis = rs.getString("jenis");
                        String nama = rs.getString("nama");
                        double kapasitas = rs.getDouble("kapasitas_maks");
                        StatusSumber status = StatusSumber.valueOf(rs.getString("status"));
                        int prioritas = rs.getInt("urutan_prioritas");
                        boolean prioritasNull = rs.wasNull();

                        SumberEnergi sumber = buatObjekSumber(
                                jenis, nama, kapasitas, prioritasNull ? 1 : prioritas);
                        sumber.setStatus(status);
                        mg.tambahSumber(sumber);
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT nama, daya, jam_mulai, jam_selesai, prioritas FROM beban WHERE microgrid_id = ? ORDER BY id ASC")) {
                ps.setInt(1, DEFAULT_MICROGRID_ID);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Beban beban = new Beban(
                                rs.getString("nama"),
                                rs.getDouble("daya"),
                                rs.getInt("jam_mulai"),
                                rs.getInt("jam_selesai"),
                                rs.getInt("prioritas")
                        );
                        mg.tambahBeban(beban);
                    }
                }
            }

            return mg;
        } catch (SQLException | ValidasiException e) {
            throw new PenyimpananException("Gagal memuat konfigurasi microgrid dari MySQL.", e);
        }
    }

    @Override
    public void simpan(Microgrid mg) throws PenyimpananException {
        try (Connection conn = koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO microgrid (id, nama) VALUES (?, ?) ON DUPLICATE KEY UPDATE nama = VALUES(nama)")) {
                    ps.setInt(1, DEFAULT_MICROGRID_ID);
                    ps.setString(2, mg.getNama());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO baterai (id, microgrid_id, kapasitas, level_awal) VALUES (?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE kapasitas = VALUES(kapasitas), level_awal = VALUES(level_awal)")) {
                    ps.setInt(1, DEFAULT_MICROGRID_ID);
                    ps.setInt(2, DEFAULT_MICROGRID_ID);
                    ps.setDouble(3, mg.getBaterai().getKapasitas());
                    ps.setDouble(4, mg.getBaterai().getLevelAwal());
                    ps.executeUpdate();
                }

                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("DELETE FROM sumber_energi WHERE microgrid_id = " + DEFAULT_MICROGRID_ID);
                    stmt.executeUpdate("DELETE FROM beban WHERE microgrid_id = " + DEFAULT_MICROGRID_ID);
                }

                String sqlInsertSumber = """
                    INSERT INTO sumber_energi (microgrid_id, jenis, nama, kapasitas_maks, status, urutan_prioritas)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertSumber)) {
                    for (SumberEnergi s : mg.getDaftarSumber()) {
                        ps.setInt(1, DEFAULT_MICROGRID_ID);
                        ps.setString(2, konversiJenisKeKode(s));
                        ps.setString(3, s.getNama());
                        ps.setDouble(4, s.getKapasitasMaks());
                        ps.setString(5, s.getStatus().name());
                        if (s instanceof SumberCadangan) {
                            SumberCadangan sc = (SumberCadangan) s;
                            ps.setInt(6, sc.getUrutanPrioritas());
                        } else {
                            ps.setNull(6, Types.INTEGER);
                        }
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                String sqlInsertBeban = """
                    INSERT INTO beban (microgrid_id, nama, daya, jam_mulai, jam_selesai, prioritas)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertBeban)) {
                    for (Beban b : mg.getDaftarBeban()) {
                        ps.setInt(1, DEFAULT_MICROGRID_ID);
                        ps.setString(2, b.getNama());
                        ps.setDouble(3, b.getDaya());
                        ps.setInt(4, b.getJamMulai());
                        ps.setInt(5, b.getJamSelesai());
                        ps.setInt(6, b.getPrioritas());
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
            throw new PenyimpananException("Gagal menyimpan konfigurasi microgrid ke MySQL.", e);
        }
    }

    private Microgrid buatKonfigurasiAwal() throws ValidasiException {
        Baterai bateraiAwal = new Baterai(40.0, 24.0);
        Microgrid mg = new Microgrid("Microgrid Kampus", bateraiAwal);
        mg.tambahSumber(new PanelSurya("Panel Atap", 10.0));
        mg.tambahSumber(new TurbinAngin("Turbin 5 kW", 5.0));
        mg.tambahSumber(new PLN("Jaringan PLN", 15.0, 1));
        mg.tambahSumber(new Genset("Genset Diesel", 8.0, 2));

        mg.tambahBeban(new Beban("Ruang Server", 4.0, 0, 24, 1));
        mg.tambahBeban(new Beban("Laboratorium", 3.5, 8, 17, 2));
        mg.tambahBeban(new Beban("Ruang Kelas", 2.5, 7, 21, 3));
        return mg;
    }

    private String konversiJenisKeKode(SumberEnergi s) {
        if (s instanceof PanelSurya) return "PANEL_SURYA";
        if (s instanceof TurbinAngin) return "TURBIN_ANGIN";
        if (s instanceof PLN) return "PLN";
        return "GENSET";
    }

    private SumberEnergi buatObjekSumber(String jenis, String nama, double kapasitas, int prioritas)
            throws ValidasiException {
        switch (jenis.toUpperCase()) {
            case "PANEL_SURYA":
            case "PANEL SURYA":
                return new PanelSurya(nama, kapasitas);
            case "TURBIN_ANGIN":
            case "TURBIN ANGIN":
                return new TurbinAngin(nama, kapasitas);
            case "PLN":
                return new PLN(nama, kapasitas, prioritas);
            case "GENSET":
                return new Genset(nama, kapasitas, prioritas);
            default:
                throw new ValidasiException("Jenis sumber tidak dikenali: " + jenis);
        }
    }
}