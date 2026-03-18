package peminjaman;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    private static final String URL = System.getProperty(
            "peminjaman.db.url",
            "jdbc:mysql://localhost:3306/peminjaman_sekolah?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"
    );
    private static final String USER = System.getProperty("peminjaman.db.user", "root");
    private static final String PASS = System.getProperty("peminjaman.db.pass", "");

    public static Connection getKoneksi() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException | SQLException e) {
            throw new IllegalStateException("Gagal terhubung ke database peminjaman sekolah.", e);
        }
    }
}
