
package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import model.Pengembalian;
import util.Koneksi;

/**
 * Implementasi DAO untuk pengembalian kendaraan.
 */
public class PengembalianDAOImpl implements PengembalianDAO {

    @Override
    public boolean simpan(Pengembalian pengembalian)
            throws SQLException {

        String cekSewa =
            "UPDATE penyewaan "
            + "SET status = 'SELESAI' "
            + "WHERE id_sewa = ? AND status = 'BERJALAN'";

        String insertPengembalian =
            "INSERT INTO pengembalian "
            + "(id_sewa, tgl_kembali, denda, catatan) "
            + "VALUES (?, ?, ?, ?)";

        String updateKendaraan =
            "UPDATE kendaraan k "
            + "JOIN detail_sewa ds "
            + "ON k.id_kendaraan = ds.id_kendaraan "
            + "SET k.status = 'TERSEDIA' "
            + "WHERE ds.id_sewa = ? "
            + "AND k.status = 'DISEWA'";

        try (Connection conn = Koneksi.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // 1. Pastikan penyewaan masih berjalan
                try (PreparedStatement ps =
                        conn.prepareStatement(cekSewa)) {

                    ps.setInt(1, pengembalian.getIdSewa());

                    int berhasil = ps.executeUpdate();

                    if (berhasil != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                // 2. Simpan tanggal kembali dan denda
                try (PreparedStatement ps =
                        conn.prepareStatement(
                            insertPengembalian,
                            PreparedStatement.RETURN_GENERATED_KEYS
                        )) {

                    ps.setInt(1, pengembalian.getIdSewa());

                    ps.setDate(
                        2,
                        Date.valueOf(
                            pengembalian.getTanggalKembali()
                        )
                    );

                    ps.setBigDecimal(
                        3,
                        pengembalian.getDenda()
                    );

                    ps.setString(
                        4,
                        pengembalian.getCatatan()
                    );

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            pengembalian.setIdKembali(
                                rs.getInt(1)
                            );
                        }
                    }
                }

                // 3. Kembalikan status kendaraan menjadi TERSEDIA
                try (PreparedStatement ps =
                        conn.prepareStatement(updateKendaraan)) {

                    ps.setInt(1, pengembalian.getIdSewa());
                    ps.executeUpdate();
                }

                // 4. Simpan seluruh perubahan
                conn.commit();

                return true;

            } catch (SQLException | RuntimeException ex) {

                conn.rollback();
                throw ex;

            } finally {

                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public Pengembalian cariByIdSewa(int idSewa)
            throws SQLException {

        String sql =
            "SELECT id_kembali, id_sewa, tgl_kembali, "
            + "denda, catatan "
            + "FROM pengembalian "
            + "WHERE id_sewa = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSewa);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    LocalDate tanggal =
                        rs.getDate("tgl_kembali").toLocalDate();

                    return new Pengembalian(
                        rs.getInt("id_kembali"),
                        rs.getInt("id_sewa"),
                        tanggal,
                        rs.getBigDecimal("denda"),
                        rs.getString("catatan")
                    );
                }
            }
        }

        return null;
    }
}
