package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kendaraan;
import model.Mobil;
import model.Motor;
import util.Koneksi;

public class KendaraanDAOImpl implements KendaraanDAO {

    private Kendaraan buatObjek(ResultSet rs) throws SQLException {

        int id = rs.getInt("id_kendaraan");
        String plat = rs.getString("plat");
        String merek = rs.getString("merek");
        String jenis = rs.getString("jenis");
        java.math.BigDecimal harga =
                rs.getBigDecimal("harga_per_hari");
        String status = rs.getString("status");

        if (Kendaraan.MOBIL.equals(jenis)) {
            return new Mobil(
                id, plat, merek, harga, status
            );
        }

        if (Kendaraan.MOTOR.equals(jenis)) {
            return new Motor(
                id, plat, merek, harga, status
            );
        }

        throw new SQLException(
            "Jenis kendaraan tidak dikenal: " + jenis
        );
    }

    @Override
    public List<Kendaraan> ambilSemua() throws SQLException {

        List<Kendaraan> daftar = new ArrayList<>();

        String sql = "SELECT id_kendaraan, plat, merek, "
                + "jenis, harga_per_hari, status "
                + "FROM kendaraan ORDER BY id_kendaraan DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(buatObjek(rs));
            }
        }

        return daftar;
    }

    @Override
    public List<Kendaraan> cari(String kataKunci) throws SQLException {

        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return ambilSemua();
        }

        List<Kendaraan> daftar = new ArrayList<>();

        String sql = "SELECT id_kendaraan, plat, merek, "
                + "jenis, harga_per_hari, status "
                + "FROM kendaraan "
                + "WHERE UPPER(plat) LIKE UPPER(?) "
                + "OR UPPER(merek) LIKE UPPER(?) "
                + "OR UPPER(status) LIKE UPPER(?) "
                + "ORDER BY id_kendaraan DESC";

        String keyword = "%" + kataKunci.trim() + "%";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    daftar.add(buatObjek(rs));
                }
            }
        }

        return daftar;
    }

    @Override
    public boolean tambah(Kendaraan kendaraan) throws SQLException {

        String sql = "INSERT INTO kendaraan "
                + "(plat, merek, jenis, harga_per_hari, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 sql,
                 PreparedStatement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, kendaraan.getPlat());
            ps.setString(2, kendaraan.getMerek());
            ps.setString(3, kendaraan.getJenis());
            ps.setBigDecimal(4, kendaraan.getHargaPerHari());
            ps.setString(5, kendaraan.getStatus());

            int hasil = ps.executeUpdate();

            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        kendaraan.setIdKendaraan(rs.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean ubah(Kendaraan kendaraan) throws SQLException {

        String sql = "UPDATE kendaraan SET "
                + "plat = ?, "
                + "merek = ?, "
                + "jenis = ?, "
                + "harga_per_hari = ?, "
                + "status = ? "
                + "WHERE id_kendaraan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kendaraan.getPlat());
            ps.setString(2, kendaraan.getMerek());
            ps.setString(3, kendaraan.getJenis());
            ps.setBigDecimal(4, kendaraan.getHargaPerHari());
            ps.setString(5, kendaraan.getStatus());
            ps.setInt(6, kendaraan.getIdKendaraan());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int idKendaraan) throws SQLException {

        String sql = "DELETE FROM kendaraan "
                + "WHERE id_kendaraan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKendaraan);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubahStatus(
            int idKendaraan,
            String status) throws SQLException {

        if (!Kendaraan.TERSEDIA.equals(status)
                && !Kendaraan.DISEWA.equals(status)
                && !Kendaraan.SERVIS.equals(status)) {

            throw new IllegalArgumentException(
                "Status kendaraan tidak valid."
            );
        }

        String sql = "UPDATE kendaraan "
                + "SET status = ? "
                + "WHERE id_kendaraan = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idKendaraan);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean platSudahDigunakan(
            String plat,
            int idKecuali) throws SQLException {

        String sql = "SELECT COUNT(*) FROM kendaraan "
                + "WHERE UPPER(plat) = UPPER(?) "
                + "AND id_kendaraan <> ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, plat);
            ps.setInt(2, idKecuali);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }
}