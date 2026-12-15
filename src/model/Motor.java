
package model;

import java.math.BigDecimal;

public class Motor extends Kendaraan {

    public Motor(
            String plat,
            String merek,
            BigDecimal hargaPerHari,
            String status) {

        super(plat, merek, hargaPerHari, status);
    }

    public Motor(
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
        return MOTOR;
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
