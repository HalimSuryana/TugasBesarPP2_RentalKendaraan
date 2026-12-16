package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Servis {

    private final int idServis;
    private final int idKendaraan;
    private final LocalDate tanggalMasuk;
    private final LocalDate tanggalSelesai;
    private final BigDecimal biaya;
    private final String keterangan;

    public Servis(
            int idServis,
            int idKendaraan,
            LocalDate tanggalMasuk,
            LocalDate tanggalSelesai,
            BigDecimal biaya,
            String keterangan) {

        this.idServis = idServis;
        this.idKendaraan = idKendaraan;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalSelesai = tanggalSelesai;
        this.biaya = biaya;
        this.keterangan = keterangan;
    }

    public int getIdServis() {
        return idServis;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    public BigDecimal getBiaya() {
        return biaya;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public boolean isSelesai() {
        return tanggalSelesai != null;
    }
}