
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Pelanggan;
import util.Koneksi;

/**
 * Implementasi operasi database pelanggan.
 */
public class PelangganDAOImpl implements PelangganDAO {

    @Override
    public List<Pelanggan> semua() throws SQLException {

        List<Pelanggan> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pelanggan ORDER BY id_pelanggan DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(ambilPelanggan(rs));
            }
        }

        return daftar;
    }

    @Override
    public List<Pelanggan> cari(String kataKunci) throws SQLException {

        List<Pelanggan> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pelanggan "
                   + "WHERE nama LIKE ? OR nik LIKE ? "
                   + "ORDER BY id_pelanggan DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String keyword = "%" + kataKunci.trim() + "%";

            ps.setString(1, keyword);
            ps.setString(2, keyword);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    daftar.add(ambilPelanggan(rs));
                }
            }
        }

        return daftar;
    }

    @Override
    public void tambah(Pelanggan pelanggan) throws SQLException {

        String sql = "INSERT INTO pelanggan "
                   + "(nik, nama, no_hp, alamat) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pelanggan.getNik());
            ps.setString(2, pelanggan.getNama());
            ps.setString(3, pelanggan.getNoHp());
            ps.setString(4, pelanggan.getAlamat());

            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan pelanggan) throws SQLException {

        String sql = "UPDATE pelanggan SET "
                   + "nik = ?, nama = ?, no_hp = ?, alamat = ? "
                   + "WHERE id_pelanggan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pelanggan.getNik());
            ps.setString(2, pelanggan.getNama());
            ps.setString(3, pelanggan.getNoHp());
            ps.setString(4, pelanggan.getAlamat());
            ps.setInt(5, pelanggan.getIdPelanggan());

            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int idPelanggan) throws SQLException {

        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPelanggan);

            ps.executeUpdate();
        }
    }

    private Pelanggan ambilPelanggan(ResultSet rs)
            throws SQLException {

        return new Pelanggan(
            rs.getInt("id_pelanggan"),
            rs.getString("nik"),
            rs.getString("nama"),
            rs.getString("no_hp"),
            rs.getString("alamat")
        );
    }
}
