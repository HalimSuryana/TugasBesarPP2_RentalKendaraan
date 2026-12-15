
package model;

import java.math.BigDecimal;
import java.util.Locale;

public abstract class Kendaraan {

    public static final String MOBIL = "MOBIL";
    public static final String MOTOR = "MOTOR";

    public static final String TERSEDIA = "TERSEDIA";
    public static final String DISEWA = "DISEWA";
    public static final String SERVIS = "SERVIS";

    private int idKendaraan;
    private String plat;
    private String merek;
    private BigDecimal hargaPerHari;
    private String status;

    public Kendaraan(
            String plat,
            String merek,
            BigDecimal hargaPerHari,
            String status) {

        this(0, plat, merek, hargaPerHari, status);
    }

    public Kendaraan(
            int idKendaraan,
            String plat,
            String merek,
            BigDecimal hargaPerHari,
            String status) {

        setIdKendaraan(idKendaraan);
        setPlat(plat);
        setMerek(merek);
        setHargaPerHari(hargaPerHari);
        setStatus(status);
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        if (idKendaraan < 0) {
            throw new IllegalArgumentException(
                "ID kendaraan tidak valid."
            );
        }
        this.idKendaraan = idKendaraan;
    }

    public String getPlat() {
        return plat;
    }

    public void setPlat(String plat) {
        this.plat = plat == null
                ? "" : plat.trim().toUpperCase(Locale.ROOT);
    }

    public String getMerek() {
        return merek;
    }

    public void setMerek(String merek) {
        this.merek = merek == null ? "" : merek.trim();
    }

    public BigDecimal getHargaPerHari() {
        return hargaPerHari;
    }

    public void setHargaPerHari(BigDecimal hargaPerHari) {
        if (hargaPerHari == null
                || hargaPerHari.signum() <= 0) {
            throw new IllegalArgumentException(
                "Harga per hari harus lebih dari nol."
            );
        }

        this.hargaPerHari = hargaPerHari;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {

        String nilai = status == null
                ? "" : status.trim().toUpperCase(Locale.ROOT);

        if (!nilai.equals(TERSEDIA)
                && !nilai.equals(DISEWA)
                && !nilai.equals(SERVIS)) {

            throw new IllegalArgumentException(
                "Status kendaraan tidak valid."
            );
        }

        this.status = nilai;
    }

    // Menentukan jenis kendaraan berdasarkan subclass
    public abstract String getJenis();

    // Perhitungan harga sewa secara polimorfisme
    public abstract BigDecimal hitungHargaSewa(int durasiHari);
}
