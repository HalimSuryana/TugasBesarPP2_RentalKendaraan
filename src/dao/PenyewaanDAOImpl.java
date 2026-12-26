package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.DetailSewa;
import model.Kendaraan;
import model.Mobil;
import model.Motor;
import model.Penyewaan;
import util.Koneksi;

/**
 * Implementasi DAO penyewaan.
 */
public class PenyewaanDAOImpl implements PenyewaanDAO {

    @Override
    public List<Kendaraan> ambilKendaraanTersedia() throws SQLException {

        String sql = "SELECT k.id_kendaraan, k.plat, k.merek, k.jenis, "
                + "k.harga_per_hari, k.status FROM kendaraan k "
                + "WHERE k.status = 'TERSEDIA' "
                + "AND NOT EXISTS ("
                + "    SELECT 1 FROM detail_sewa ds "
                + "    JOIN penyewaan s ON s.id_sewa = ds.id_sewa "
                + "    WHERE ds.id_kendaraan = k.id_kendaraan "
                + "    AND s.status = 'BERJALAN'"
                + ") "
                + "ORDER BY k.merek";

        List<Kendaraan> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                if (Kendaraan.MOBIL.equals(rs.getString("jenis"))) {
                    daftar.add(new Mobil(
                            rs.getInt("id_kendaraan"),
                            rs.getString("plat"),
                            rs.getString("merek"),
                            rs.getBigDecimal("harga_per_hari"),
                            rs.getString("status")));
                } else {
                    daftar.add(new Motor(
                            rs.getInt("id_kendaraan"),
                            rs.getString("plat"),
                            rs.getString("merek"),
                            rs.getBigDecimal("harga_per_hari"),
                            rs.getString("status")));
                }
            }
        }

        return daftar;
    }

    @Override
    public List<Object[]> ambilSemua() throws SQLException {

        String sql = "SELECT s.id_sewa, p.nama, s.tgl_sewa, "
                + "s.tgl_rencana_kembali, s.total, s.status "
                + "FROM penyewaan s "
                + "JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan "
                + "ORDER BY s.id_sewa DESC";

        List<Object[]> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new Object[] {
                    rs.getInt("id_sewa"),
                    rs.getString("nama"),
                    rs.getDate("tgl_sewa"),
                    rs.getDate("tgl_rencana_kembali"),
                    rs.getBigDecimal("total"),
                    rs.getString("status")
                });
            }
        }

        return daftar;
    }

    @Override
    public void simpan(Penyewaan penyewaan) throws SQLException {

        if (penyewaan == null || penyewaan.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException(
                    "Pilih minimal satu kendaraan.");
        }

        try (Connection conn = Koneksi.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // 1. Cek penyewaan ganda sebelum menyimpan header
                for (DetailSewa detail : penyewaan.getDaftarDetail()) {
                    pastikanTidakSedangDisewa(conn, detail.getKendaraan());
                }

                // 2. Simpan header
                int idSewa = simpanHeader(conn, penyewaan);

                // 3. Kunci kendaraan, lalu simpan detail
                for (DetailSewa detail : penyewaan.getDaftarDetail()) {
                    tandaiDisewa(conn, detail.getKendaraan());
                    simpanDetail(conn, idSewa, detail);
                }

                // 4. Semua berhasil
                conn.commit();

                penyewaan.setIdSewa(idSewa);
                for (DetailSewa detail : penyewaan.getDaftarDetail()) {
                    detail.setIdSewa(idSewa);
                }

            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void pastikanTidakSedangDisewa(Connection conn, Kendaraan k)
            throws SQLException {

        String sql = "SELECT s.id_sewa FROM detail_sewa ds "
                + "JOIN penyewaan s ON s.id_sewa = ds.id_sewa "
                + "WHERE ds.id_kendaraan = ? AND s.status = 'BERJALAN' "
                + "LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdKendaraan());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new SQLException(
                            "Kendaraan " + k.getPlat()
                            + " masih dalam penyewaan aktif (ID #"
                            + rs.getInt("id_sewa") + ").");
                }
            }
        }
    }

    private int simpanHeader(Connection conn, Penyewaan p)
            throws SQLException {

        String sql = "INSERT INTO penyewaan "
                + "(id_pelanggan, id_user, tgl_sewa, "
                + "tgl_rencana_kembali, total, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdPelanggan());
            ps.setInt(2, p.getIdUser());
            ps.setDate(3, Date.valueOf(p.getTanggalSewa()));
            ps.setDate(4, Date.valueOf(p.getTanggalRencanaKembali()));
            ps.setBigDecimal(5, p.getTotal());
            ps.setString(6, p.getStatus());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Gagal mendapatkan ID penyewaan.");
    }

    private void tandaiDisewa(Connection conn, Kendaraan k)
            throws SQLException {

        String sql = "UPDATE kendaraan SET status = 'DISEWA' "
                + "WHERE id_kendaraan = ? AND status = 'TERSEDIA'";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdKendaraan());
            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Kendaraan " + k.getPlat() + " sudah tidak tersedia.");
            }
        }
    }

    private void simpanDetail(Connection conn, int idSewa, DetailSewa d)
            throws SQLException {

        String sql = "INSERT INTO detail_sewa "
                + "(id_sewa, id_kendaraan, durasi_hari, subtotal) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idSewa);
            ps.setInt(2, d.getKendaraan().getIdKendaraan());
            ps.setInt(3, d.getDurasiHari());
            ps.setBigDecimal(4, d.getSubtotal());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setIdDetail(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Object[]> ambilPenyewaanBerjalan() throws SQLException {

        String sql = "SELECT s.id_sewa, p.nama, "
                + "GROUP_CONCAT(k.plat SEPARATOR ', ') AS kendaraan, "
                + "s.tgl_sewa, s.tgl_rencana_kembali "
                + "FROM penyewaan s "
                + "JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan "
                + "JOIN detail_sewa ds ON ds.id_sewa = s.id_sewa "
                + "JOIN kendaraan k ON k.id_kendaraan = ds.id_kendaraan "
                + "WHERE s.status = 'BERJALAN' "
                + "GROUP BY s.id_sewa, p.nama, "
                + "s.tgl_sewa, s.tgl_rencana_kembali "
                + "ORDER BY s.tgl_rencana_kembali ASC";

        List<Object[]> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new Object[] {
                    rs.getInt("id_sewa"),
                    rs.getString("nama"),
                    rs.getString("kendaraan"),
                    rs.getDate("tgl_sewa"),
                    rs.getDate("tgl_rencana_kembali")
                });
            }
        }

        return daftar;
    }

    @Override
    public List<Object[]> cariPenyewaanBerjalan(String kataKunci)
            throws SQLException {

        String sql = "SELECT s.id_sewa, p.nama, "
                + "GROUP_CONCAT(k.plat SEPARATOR ', ') AS kendaraan, "
                + "s.tgl_sewa, s.tgl_rencana_kembali, s.status "
                + "FROM penyewaan s "
                + "JOIN pelanggan p ON p.id_pelanggan = s.id_pelanggan "
                + "JOIN detail_sewa ds ON ds.id_sewa = s.id_sewa "
                + "JOIN kendaraan k ON k.id_kendaraan = ds.id_kendaraan "
                + "WHERE s.status = 'BERJALAN' "
                + "AND (p.nama LIKE ? OR EXISTS ("
                + "    SELECT 1 FROM detail_sewa ds2 "
                + "    JOIN kendaraan k2 "
                + "    ON k2.id_kendaraan = ds2.id_kendaraan "
                + "    WHERE ds2.id_sewa = s.id_sewa "
                + "    AND k2.plat LIKE ?"
                + ")) "
                + "GROUP BY s.id_sewa, p.nama, "
                + "s.tgl_sewa, s.tgl_rencana_kembali, s.status "
                + "ORDER BY s.tgl_rencana_kembali ASC";

        List<Object[]> daftar = new ArrayList<>();
        String parameter = "%"
                + (kataKunci == null ? "" : kataKunci.trim())
                + "%";

        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, parameter);
            ps.setString(2, parameter);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Object[] {
                        rs.getInt("id_sewa"),
                        rs.getString("nama"),
                        rs.getString("kendaraan"),
                        rs.getDate("tgl_sewa"),
                        rs.getDate("tgl_rencana_kembali"),
                        rs.getString("status")
                    });
                }
            }
        }

        return daftar;
    }

    @Override
    public Penyewaan cariPenyewaanBerjalan(int idSewa) throws SQLException {

        String sql = "SELECT id_sewa, id_pelanggan, id_user, "
                + "tgl_sewa, tgl_rencana_kembali "
                + "FROM penyewaan "
                + "WHERE id_sewa = ? AND status = 'BERJALAN'";

        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSewa);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Penyewaan p = new Penyewaan(
                            rs.getInt("id_pelanggan"),
                            rs.getInt("id_user"),
                            rs.getDate("tgl_sewa").toLocalDate(),
                            rs.getDate("tgl_rencana_kembali").toLocalDate());
                    p.setIdSewa(rs.getInt("id_sewa"));
                    return p;
                }
            }
        }

        return null;
    }
}