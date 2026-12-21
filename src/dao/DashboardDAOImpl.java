
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

import model.DashboardStatistik;
import util.Koneksi;

/**
 * Implementasi pengambilan statistik Dashboard
 * dari database MySQL.
 */
public class DashboardDAOImpl implements DashboardDAO {

    @Override
    public DashboardStatistik ambilStatistik()
            throws SQLException {

        String sql =
                "SELECT "

                // Jumlah kendaraan yang sedang disewa
                + "(SELECT COUNT(*) FROM kendaraan "
                + "WHERE status = 'DISEWA') "
                + "AS kendaraan_disewa, "

                // Jumlah kendaraan tersedia
                + "(SELECT COUNT(*) FROM kendaraan "
                + "WHERE status = 'TERSEDIA') "
                + "AS kendaraan_tersedia, "

                // Penyewaan yang harus kembali hari ini
                + "(SELECT COUNT(*) FROM penyewaan "
                + "WHERE status = 'BERJALAN' "
                + "AND tgl_rencana_kembali = CURDATE()) "
                + "AS jatuh_tempo_hari_ini, "

                // Pendapatan penyewaan pada bulan berjalan
                + "(SELECT COALESCE(SUM(total), 0) "
                + "FROM penyewaan "
                + "WHERE tgl_sewa >= DATE_FORMAT("
                + "CURDATE(), '%Y-%m-01') "
                + "AND tgl_sewa < DATE_ADD("
                + "DATE_FORMAT(CURDATE(), '%Y-%m-01'), "
                + "INTERVAL 1 MONTH)) "
                + "AS pendapatan_bulan_ini";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                int kendaraanDisewa =
                        rs.getInt("kendaraan_disewa");

                int kendaraanTersedia =
                        rs.getInt("kendaraan_tersedia");

                int jatuhTempoHariIni =
                        rs.getInt("jatuh_tempo_hari_ini");

                BigDecimal pendapatanBulanIni =
                        rs.getBigDecimal("pendapatan_bulan_ini");

                if (pendapatanBulanIni == null) {
                    pendapatanBulanIni = BigDecimal.ZERO;
                }

                return new DashboardStatistik(
                        kendaraanDisewa,
                        kendaraanTersedia,
                        jatuhTempoHariIni,
                        pendapatanBulanIni
                );
            }
        }

        throw new SQLException(
                "Gagal mengambil statistik Dashboard."
        );
    }
}
