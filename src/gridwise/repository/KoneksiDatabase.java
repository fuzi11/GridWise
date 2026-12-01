package gridwise.repository;

import gridwise.exception.PenyimpananException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
            throw new PenyimpananException(
                    "Gagal terhubung ke MySQL (pastikan MySQL aktif dan database gridwise_db beserta tabelnya sudah dibuat).", e);
        }
    }
}