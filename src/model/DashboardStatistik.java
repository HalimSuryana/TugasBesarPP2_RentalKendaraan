
package model;

import java.math.BigDecimal;

/**
 * Menampung data statistik Dashboard.
 */
public class DashboardStatistik {

    private final int kendaraanDisewa;
    private final int kendaraanTersedia;
    private final int jatuhTempoHariIni;
    private final BigDecimal pendapatanBulanIni;

    public DashboardStatistik(
            int kendaraanDisewa,
            int kendaraanTersedia,
            int jatuhTempoHariIni,
            BigDecimal pendapatanBulanIni) {

        this.kendaraanDisewa = kendaraanDisewa;
        this.kendaraanTersedia = kendaraanTersedia;
        this.jatuhTempoHariIni = jatuhTempoHariIni;
        this.pendapatanBulanIni = pendapatanBulanIni;
    }

    public int getKendaraanDisewa() {
        return kendaraanDisewa;
    }

    public int getKendaraanTersedia() {
        return kendaraanTersedia;
    }

    public int getJatuhTempoHariIni() {
        return jatuhTempoHariIni;
    }

    public BigDecimal getPendapatanBulanIni() {
        return pendapatanBulanIni;
    }
}
