package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Servis;
import util.Koneksi;

public class ServisDAOImpl implements ServisDAO {

    @Override
    public List<Servis> ambilSemua() throws SQLException {

        List<Servis> daftar = new ArrayList<>();

        String sql = "SELECT * FROM servis "
                + "ORDER BY id_servis DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Date selesai = rs.getDate("tgl_selesai");

                daftar.add(new Servis(
                    rs.getInt("id_servis"),
                    rs.getInt("id_kendaraan"),
                    rs.getDate("tgl_masuk").toLocalDate(),
                    selesai == null ? null : selesai.toLocalDate(),
                    rs.getBigDecimal("biaya"),
                    rs.getString("keterangan")
                ));
            }
        }

        return daftar;
    }

    @Override
    public boolean masukServis(
            int idKendaraan,
            LocalDate tanggalMasuk,
            String keterangan) throws SQLException {

        if (idKendaraan <= 0 || tanggalMasuk == null) {
            throw new IllegalArgumentException(
                "Kendaraan dan tanggal wajib diisi."
            );
        }

        if (tanggalMasuk.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Tanggal masuk tidak boleh melebihi hari ini."
            );
        }

        if (keterangan == null
                || keterangan.trim().isEmpty()
                || keterangan.trim().length() > 200) {

            throw new IllegalArgumentException(
                "Keterangan wajib diisi, maksimal 200 karakter."
            );
        }

        String updateKendaraan =
            "UPDATE kendaraan SET status = 'SERVIS' "
            + "WHERE id_kendaraan = ? "
            + "AND status = 'TERSEDIA'";

        String insertServis =
            "INSERT INTO servis "
            + "(id_kendaraan, tgl_masuk, biaya, keterangan) "
            + "VALUES (?, ?, 0, ?)";

        try (Connection conn = Koneksi.getConnection()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement ps =
                        conn.prepareStatement(updateKendaraan)) {

                    ps.setInt(1, idKendaraan);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(insertServis)) {

                    ps.setInt(1, idKendaraan);
                    ps.setDate(2, Date.valueOf(tanggalMasuk));
                    ps.setString(3, keterangan.trim());

                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean selesaiServis(
            int idServis,
            LocalDate tanggalSelesai,
            BigDecimal biaya) throws SQLException {

        if (idServis <= 0 || tanggalSelesai == null) {
            throw new IllegalArgumentException(
                "Pilih data servis dan isi tanggal selesai."
            );
        }

        if (tanggalSelesai.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Tanggal selesai tidak boleh melebihi hari ini."
            );
        }

        if (biaya == null || biaya.signum() < 0
                || biaya.stripTrailingZeros().scale() > 2
                || biaya.compareTo(
                    new BigDecimal("9999999999.99")) > 0) {

            throw new IllegalArgumentException(
                "Biaya servis tidak valid."
            );
        }

        String cekServis =
            "SELECT id_kendaraan, tgl_masuk "
            + "FROM servis WHERE id_servis = ? "
            + "AND tgl_selesai IS NULL FOR UPDATE";

        String updateServis =
            "UPDATE servis SET tgl_selesai = ?, biaya = ? "
            + "WHERE id_servis = ? "
            + "AND tgl_selesai IS NULL";

        String updateKendaraan =
            "UPDATE kendaraan SET status = 'TERSEDIA' "
            + "WHERE id_kendaraan = ? "
            + "AND status = 'SERVIS'";

        try (Connection conn = Koneksi.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int idKendaraan;

                try (PreparedStatement ps =
                        conn.prepareStatement(cekServis)) {

                    ps.setInt(1, idServis);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        idKendaraan =
                            rs.getInt("id_kendaraan");

                        LocalDate tanggalMasuk =
                            rs.getDate("tgl_masuk")
                              .toLocalDate();

                        if (tanggalSelesai.isBefore(
                                tanggalMasuk)) {

                            throw new IllegalArgumentException(
                                "Tanggal selesai tidak boleh "
                                + "sebelum tanggal masuk."
                            );
                        }
                    }
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(updateServis)) {

                    ps.setDate(
                        1, Date.valueOf(tanggalSelesai)
                    );

                    ps.setBigDecimal(2, biaya);
                    ps.setInt(3, idServis);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        conn.prepareStatement(updateKendaraan)) {

                    ps.setInt(1, idKendaraan);

                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }
    }
}