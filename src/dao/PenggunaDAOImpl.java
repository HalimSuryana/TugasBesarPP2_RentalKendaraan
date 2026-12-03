package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Admin;
import model.Pengguna;
import model.Petugas;
import util.Koneksi;
import util.PasswordUtil;

public class PenggunaDAOImpl implements PenggunaDAO {

    private static final String SQL_LOGIN =
            "SELECT id_user, username, nama_lengkap, password_hash, salt, role "
          + "FROM users WHERE username = ? AND aktif = 1";

    @Override
    public Pengguna login(String username, String password) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SQL_LOGIN)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                if (!PasswordUtil.cocok(rs.getString("salt"), password, rs.getString("password_hash"))) {
                    return null;
                }
                int id = rs.getInt("id_user");
                String nama = rs.getString("nama_lengkap");
                // Polimorfisme: dikembalikan sebagai tipe umum Pengguna
                if ("ADMIN".equals(rs.getString("role"))) {
                    return new Admin(id, username, nama);
                }
                return new Petugas(id, username, nama);
            }
        }
    }
}
