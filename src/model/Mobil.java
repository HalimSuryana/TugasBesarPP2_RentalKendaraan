
package model;

import java.math.BigDecimal;

public class Mobil extends Kendaraan {

    public Mobil(
            String plat,
            String merek,
            BigDecimal hargaPerHari,
            String status) {

        super(plat, merek, hargaPerHari, status);
    }

    public Mobil(
            int idKendaraan,
            String plat,
            String merek,
            BigDecimal hargaPerHari,
            String status) {

        super(
            idKendaraan,
            plat,
            merek,
            hargaPerHari,
            status
        );
    }

    @Override
    public String getJenis() {
        return MOBIL;
    }

    @Override
    public BigDecimal hitungHargaSewa(int durasiHari) {

        if (durasiHari <= 0) {
            throw new IllegalArgumentException(
                "Durasi sewa harus lebih dari nol."
            );
        }

        return getHargaPerHari().multiply(
            BigDecimal.valueOf(durasiHari)
        );
    }
}
