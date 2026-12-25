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

    // Mengambil seluruh data kendaraan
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

    // B-30: Mengambil kendaraan yang tersedia untuk disewa
    @Override
    public List<Kendaraan> ambilTersedia() throws SQLException {

        List<Kendaraan> daftar = new ArrayList<>();

        String sql = "SELECT id_kendaraan, plat, merek, "
                + "jenis, harga_per_hari, status "
                + "FROM kendaraan "
                + "WHERE status = 'TERSEDIA' "
                + "ORDER BY id_kendaraan DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(buatObjek(rs));
            }
        }

        return daftar;
    }

    // Menambahkan data kendaraan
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

        // B-30: Status servis harus melalui menu Servis
        if (Kendaraan.SERVIS.equals(kendaraan.getStatus())) {

            throw new SQLException(
                "Gunakan menu Servis untuk memulai servis."
            );
        }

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

    // Mengubah data kendaraan
    @Override
    public boolean ubah(Kendaraan kendaraan) throws SQLException {

        // B-30: Mencegah perubahan status servis secara manual
        String sql = "UPDATE kendaraan SET "
                + "plat = ?, "
                + "merek = ?, "
                + "jenis = ?, "
                + "harga_per_hari = ?, "
                + "status = ? "
                + "WHERE id_kendaraan = ? "
                + "AND ((status = 'SERVIS' AND ? = 'SERVIS') "
                + "OR (status <> 'SERVIS' AND ? <> 'SERVIS'))";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kendaraan.getPlat());
            ps.setString(2, kendaraan.getMerek());
            ps.setString(3, kendaraan.getJenis());
            ps.setBigDecimal(4, kendaraan.getHargaPerHari());
            ps.setString(5, kendaraan.getStatus());
            ps.setInt(6, kendaraan.getIdKendaraan());
            ps.setString(7, kendaraan.getStatus());
            ps.setString(8, kendaraan.getStatus());

            return ps.executeUpdate() > 0;
        }
    }

    // Menghapus data kendaraan
    @Override
    public boolean hapus(int idKendaraan) throws SQLException {

        String sql = "DELETE FROM kendaraan "
                + "WHERE id_kendaraan = ? "
                + "AND status <> 'SERVIS'";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKendaraan);

            return ps.executeUpdate() > 0;
        }
    }

    // Mengubah status kendaraan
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

        // B-30: Status servis dikelola melalui ServisDAO
        String sql = "UPDATE kendaraan "
                + "SET status = ? "
                + "WHERE id_kendaraan = ? "
                + "AND status <> 'SERVIS' "
                + "AND ? <> 'SERVIS'";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idKendaraan);
            ps.setString(3, status);

            return ps.executeUpdate() > 0;
        }
    }

    // Memeriksa apakah plat kendaraan sudah digunakan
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