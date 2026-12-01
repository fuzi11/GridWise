package gridwise.repository;

import gridwise.exception.PenyimpananException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Mengelola koneksi tunggal ke basis data MySQL gridwise_db (Singleton).
 */
public class KoneksiDatabase {
    private static KoneksiDatabase instance;
    private final String url;
    private final String user;
    private final String password;

    private KoneksiDatabase() throws PenyimpananException {
        this.url = "jdbc:mysql://localhost:3307/gridwise_db?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
        this.user = "root";
        this.password = "";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new PenyimpananException("Driver MySQL Connector/J tidak ditemukan di Libraries.", e);
        }
    }

    public static synchronized KoneksiDatabase getInstance() throws PenyimpananException {
        if (instance == null) {
            instance = new KoneksiDatabase();
        }
        return instance;
    }

    public Connection getKoneksi() throws PenyimpananException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal terhubung ke server MySQL (pastikan MySQL aktif dan database gridwise_db sudah dibuat).", e);
        }
    }

    /**
     * Membuat seluruh tabel basis data di MySQL jika belum tersedia.
     */
    public void inisialisasiSkema() throws PenyimpananException {
        String sqlMicrogrid = """
            CREATE TABLE IF NOT EXISTS microgrid (
                id INT PRIMARY KEY,
                nama VARCHAR(100) NOT NULL
            ) ENGINE=InnoDB;
            """;

        String sqlSumber = """
            CREATE TABLE IF NOT EXISTS sumber_energi (
                id INT PRIMARY KEY AUTO_INCREMENT,
                microgrid_id INT NOT NULL,
                jenis VARCHAR(30) NOT NULL,
                nama VARCHAR(100) NOT NULL UNIQUE,
                kapasitas_maks DOUBLE NOT NULL,
                status VARCHAR(20) NOT NULL,
                urutan_prioritas INT NULL,
                FOREIGN KEY (microgrid_id) REFERENCES microgrid(id) ON DELETE CASCADE
            ) ENGINE=InnoDB;
            """;

        String sqlBaterai = """
            CREATE TABLE IF NOT EXISTS baterai (
                id INT PRIMARY KEY AUTO_INCREMENT,
                microgrid_id INT NOT NULL UNIQUE,
                kapasitas DOUBLE NOT NULL,
                level_awal DOUBLE NOT NULL,
                FOREIGN KEY (microgrid_id) REFERENCES microgrid(id) ON DELETE CASCADE
            ) ENGINE=InnoDB;
            """;

        String sqlBeban = """
            CREATE TABLE IF NOT EXISTS beban (
                id INT PRIMARY KEY AUTO_INCREMENT,
                microgrid_id INT NOT NULL,
                nama VARCHAR(100) NOT NULL UNIQUE,
                daya DOUBLE NOT NULL,
                jam_mulai INT NOT NULL,
                jam_selesai INT NOT NULL,
                prioritas INT NOT NULL,
                FOREIGN KEY (microgrid_id) REFERENCES microgrid(id) ON DELETE CASCADE
            ) ENGINE=InnoDB;
            """;

        String sqlSimulasi = """
            CREATE TABLE IF NOT EXISTS simulasi (
                id INT PRIMARY KEY AUTO_INCREMENT,
                waktu_mulai VARCHAR(50) NOT NULL,
                durasi_jam INT NOT NULL,
                skenario VARCHAR(30) NOT NULL,
                level_awal_baterai DOUBLE NOT NULL
            ) ENGINE=InnoDB;
            """;

        String sqlCatatan = """
            CREATE TABLE IF NOT EXISTS catatan_simulasi (
                id INT PRIMARY KEY AUTO_INCREMENT,
                simulasi_id INT NOT NULL,
                jam_ke INT NOT NULL,
                total_produksi DOUBLE NOT NULL,
                total_konsumsi DOUBLE NOT NULL,
                level_baterai DOUBLE NOT NULL,
                energi_cadangan DOUBLE NOT NULL,
                energi_terbuang DOUBLE NOT NULL,
                baterai_minimum TINYINT(1) NOT NULL,
                beban_diputus TEXT,
                FOREIGN KEY (simulasi_id) REFERENCES simulasi(id) ON DELETE CASCADE
            ) ENGINE=InnoDB;
            """;

        try (Connection conn = getKoneksi(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlMicrogrid);
            stmt.execute(sqlSumber);
            stmt.execute(sqlBaterai);
            stmt.execute(sqlBeban);
            stmt.execute(sqlSimulasi);
            stmt.execute(sqlCatatan);
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menginisialisasi skema tabel MySQL.", e);
        }
    }
}