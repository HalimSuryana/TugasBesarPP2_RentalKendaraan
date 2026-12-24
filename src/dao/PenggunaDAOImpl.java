package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Admin;
import model.Pengguna;
import model.Petugas;
import model.AkunPengguna;

import util.Koneksi;
import util.PasswordUtil;

public class PenggunaDAOImpl implements PenggunaDAO {

    private static final String SQL_LOGIN =
            "SELECT id_user, username, nama_lengkap, "
          + "password_hash, salt, role "
          + "FROM users WHERE username = ? AND aktif = 1";

    @Override
    public Pengguna login(
            String username,
            String password) throws SQLException {

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps =
                     c.prepareStatement(SQL_LOGIN)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                if (!PasswordUtil.cocok(
                        rs.getString("salt"),
                        password,
                        rs.getString("password_hash"))) {
                    return null;
                }

                int id = rs.getInt("id_user");
                String nama = rs.getString("nama_lengkap");

                if ("ADMIN".equals(rs.getString("role"))) {
                    return new Admin(id, username, nama);
                }

                return new Petugas(id, username, nama);
            }
        }
    }

    @Override
    public List<AkunPengguna> ambilSemuaPetugas()
            throws SQLException {

        List<AkunPengguna> daftar = new ArrayList<>();

        String sql =
                "SELECT id_user, username, nama_lengkap, "
              + "role, aktif FROM users "
              + "WHERE role = 'PETUGAS' "
              + "ORDER BY id_user DESC";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                daftar.add(new AkunPengguna(
                        rs.getInt("id_user"),
                        rs.getString("username"),
                        rs.getString("nama_lengkap"),
                        rs.getString("role"),
                        rs.getBoolean("aktif")
                ));
            }
        }

        return daftar;
    }

    @Override
    public void tambahPetugas(
            String username,
            String namaLengkap,
            String password) throws SQLException {

        if (!PasswordUtil.validasiPassword(password)) {
            throw new SQLException(
                    PasswordUtil.pesanValidasiPassword()
            );
        }

        String salt = PasswordUtil.buatSalt();
        String passwordHash =
                PasswordUtil.hash(salt, password);

        String sql =
                "INSERT INTO users "
              + "(username, nama_lengkap, password_hash, "
              + "salt, role, aktif) "
              + "VALUES (?, ?, ?, ?, 'PETUGAS', 1)";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, namaLengkap);
            ps.setString(3, passwordHash);
            ps.setString(4, salt);

            ps.executeUpdate();
        }
    }

    @Override
    public void ubahPetugas(
            int idUser,
            String username,
            String namaLengkap,
            String passwordBaru) throws SQLException {

        String sql;

        if (passwordBaru == null || passwordBaru.isEmpty()) {

            sql = "UPDATE users SET username = ?, "
                + "nama_lengkap = ? "
                + "WHERE id_user = ? AND role = 'PETUGAS'";

            try (Connection c = Koneksi.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, namaLengkap);
                ps.setInt(3, idUser);

                ps.executeUpdate();
            }

        } else {

            if (!PasswordUtil.validasiPassword(passwordBaru)) {
                throw new SQLException(
                        PasswordUtil.pesanValidasiPassword()
                );
            }

            String salt = PasswordUtil.buatSalt();
            String hash =
                    PasswordUtil.hash(salt, passwordBaru);

            sql = "UPDATE users SET username = ?, "
                + "nama_lengkap = ?, password_hash = ?, salt = ? "
                + "WHERE id_user = ? AND role = 'PETUGAS'";

            try (Connection c = Koneksi.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, namaLengkap);
                ps.setString(3, hash);
                ps.setString(4, salt);
                ps.setInt(5, idUser);

                ps.executeUpdate();
            }
        }
    }

    @Override
    public void nonaktifkanPetugas(int idUser)
            throws SQLException {

        String sql =
                "UPDATE users SET aktif = 0 "
              + "WHERE id_user = ? AND role = 'PETUGAS'";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
    }
}