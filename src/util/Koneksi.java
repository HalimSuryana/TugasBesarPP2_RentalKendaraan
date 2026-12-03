package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Pembuat koneksi JDBC. Kredensial dibaca dari db.properties (tidak ditanam di kode). */
public final class Koneksi {

    private static final String FILE_KONFIG = "db.properties";
    private static Properties konfig;

    private Koneksi() { }

    private static Properties muatKonfig() throws SQLException {
        if (konfig == null) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(FILE_KONFIG)) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("File db.properties tidak ditemukan. "
                        + "Salin db.properties.example menjadi db.properties lalu isi.", e);
            }
            konfig = p;
        }
        return konfig;
    }

    public static Connection getConnection() throws SQLException {
        Properties p = muatKonfig();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }
}
