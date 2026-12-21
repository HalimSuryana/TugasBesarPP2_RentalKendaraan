package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header penyewaan (tabel penyewaan) beserta daftar detailnya.
 */
public class Penyewaan {

    public static final String BERJALAN = "BERJALAN";
    public static final String SELESAI = "SELESAI";

    private int idSewa;
    private final int idPelanggan;
    private final int idUser;
    private final LocalDate tanggalSewa;
    private final LocalDate tanggalRencanaKembali;
    private final String status = BERJALAN;
    private final List<DetailSewa> daftarDetail = new ArrayList<>();

    public Penyewaan(
            int idPelanggan,
            int idUser,
            LocalDate tanggalSewa,
            LocalDate tanggalRencanaKembali) {

        if (idPelanggan <= 0) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }

        if (idUser <= 0) {
            throw new IllegalArgumentException("Petugas tidak valid.");
        }

        if (tanggalSewa == null || tanggalRencanaKembali == null) {
            throw new IllegalArgumentException("Tanggal wajib diisi.");
        }

        if (tanggalRencanaKembali.isBefore(tanggalSewa)) {
            throw new IllegalArgumentException(
                "Tanggal rencana kembali tidak boleh sebelum tanggal sewa."
            );
        }

        this.idPelanggan = idPelanggan;
        this.idUser = idUser;
        this.tanggalSewa = tanggalSewa;
        this.tanggalRencanaKembali = tanggalRencanaKembali;
    }

    /** Menambah kendaraan ke transaksi. Durasi dihitung dari tanggal. */
    public void tambahKendaraan(Kendaraan kendaraan) {

        DetailSewa detail = new DetailSewa(kendaraan, getDurasiHari());

        for (DetailSewa d : daftarDetail) {
            if (d.getKendaraan().getIdKendaraan()
                    == kendaraan.getIdKendaraan()) {
                throw new IllegalArgumentException(
                    "Kendaraan sudah ada di daftar sewa."
                );
            }
        }

        daftarDetail.add(detail);
    }

    public void hapusKendaraan(int idKendaraan) {
        daftarDetail.removeIf(
            d -> d.getKendaraan().getIdKendaraan() == idKendaraan
        );
    }

    public int getDurasiHari() {
        // Sewa dan kembali di hari yang sama dihitung 1 hari
        return (int) Math.max(1, ChronoUnit.DAYS.between(
            tanggalSewa, tanggalRencanaKembali
        ));
    }

    /** Total = jumlah seluruh subtotal detail. */
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (DetailSewa d : daftarDetail) {
            total = total.add(d.getSubtotal());
        }

        return total;
    }

    public List<DetailSewa> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public int getIdSewa() {
        return idSewa;
    }

    public void setIdSewa(int idSewa) {
        this.idSewa = idSewa;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public int getIdUser() {
        return idUser;
    }

    public LocalDate getTanggalSewa() {
        return tanggalSewa;
    }

    public LocalDate getTanggalRencanaKembali() {
        return tanggalRencanaKembali;
    }

    public String getStatus() {
        return status;
    }
}