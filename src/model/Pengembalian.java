
package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model data pengembalian kendaraan.
 */
public class Pengembalian {

    private int idKembali;
    private final int idSewa;
    private final LocalDate tanggalKembali;
    private final BigDecimal denda;
    private final String catatan;

    public Pengembalian(
            int idSewa,
            LocalDate tanggalKembali,
            BigDecimal denda,
            String catatan) {

        this(0, idSewa, tanggalKembali, denda, catatan);
    }

    public Pengembalian(
            int idKembali,
            int idSewa,
            LocalDate tanggalKembali,
            BigDecimal denda,
            String catatan) {

        if (idKembali < 0) {
            throw new IllegalArgumentException(
                "ID pengembalian tidak valid."
            );
        }

        if (idSewa <= 0) {
            throw new IllegalArgumentException(
                "ID penyewaan tidak valid."
            );
        }

        if (tanggalKembali == null) {
            throw new IllegalArgumentException(
                "Tanggal kembali wajib diisi."
            );
        }

        if (denda == null || denda.signum() < 0) {
            throw new IllegalArgumentException(
                "Denda tidak boleh negatif."
            );
        }

        this.idKembali = idKembali;
        this.idSewa = idSewa;
        this.tanggalKembali = tanggalKembali;
        this.denda = denda;
        this.catatan = catatan == null ? "" : catatan.trim();
    }

    public int getIdKembali() {
        return idKembali;
    }

    public void setIdKembali(int idKembali) {
        if (idKembali <= 0) {
            throw new IllegalArgumentException(
                "ID pengembalian tidak valid."
            );
        }
        this.idKembali = idKembali;
    }

    public int getIdSewa() {
        return idSewa;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public BigDecimal getDenda() {
        return denda;
    }

    public String getCatatan() {
        return catatan;
    }
}
