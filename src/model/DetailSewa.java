package model;

import java.math.BigDecimal;

/**
 * Detail penyewaan: satu kendaraan yang disewa (tabel detail_sewa).
 */
public class DetailSewa {

    private int idDetail;
    private int idSewa;
    private final Kendaraan kendaraan;
    private final int durasiHari;
    private final BigDecimal subtotal;

    public DetailSewa(Kendaraan kendaraan, int durasiHari) {

        if (kendaraan == null || kendaraan.getIdKendaraan() <= 0) {
            throw new IllegalArgumentException("Kendaraan wajib dipilih.");
        }

        if (!Kendaraan.TERSEDIA.equals(kendaraan.getStatus())) {
            throw new IllegalArgumentException(
                "Hanya kendaraan berstatus TERSEDIA yang bisa disewa."
            );
        }

        this.kendaraan = kendaraan;
        this.durasiHari = durasiHari;
        // Polimorfisme: dihitung oleh Mobil atau Motor
        this.subtotal = kendaraan.hitungHargaSewa(durasiHari);
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public int getIdSewa() {
        return idSewa;
    }

    public void setIdSewa(int idSewa) {
        this.idSewa = idSewa;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public int getDurasiHari() {
        return durasiHari;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}