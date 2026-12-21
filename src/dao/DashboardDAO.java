
package dao;

import java.sql.SQLException;
import model.DashboardStatistik;

/**
 * Kontrak akses data statistik Dashboard.
 */
public interface DashboardDAO {

    /**
     * Mengambil seluruh statistik Dashboard
     * berdasarkan data dari database.
     */
    DashboardStatistik ambilStatistik()
            throws SQLException;
}
