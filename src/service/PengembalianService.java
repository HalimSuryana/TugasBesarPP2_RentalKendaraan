
package service;

import dao.PengembalianDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import model.Pengembalian;
import model.Penyewaan;

/**
 * Service untuk menangani proses pengembalian kendaraan.
 */
public class PengembalianService {

    private static final BigDecimal DENDA_PER_JAM =
            new BigDecimal("50000");

    private static final int JAM_PER_HARI = 24;

    private final PengembalianDAO pengembalianDAO;

    public PengembalianService(PengembalianDAO pengembalianDAO) {
        if (pengembalianDAO == null) {
            throw new IllegalArgumentException(
                "PengembalianDAO tidak boleh kosong."
            );
        }

        this.pengembalianDAO = pengembalianDAO;
    }

    /**
     * Menghitung jumlah hari keterlambatan.
     */
    public long hitungHariTerlambat(
            LocalDate tanggalRencanaKembali,
            LocalDate tanggalAktualKembali) {

        if (tanggalRencanaKembali == null
                || tanggalAktualKembali == null) {
            throw new IllegalArgumentException(
                "Tanggal pengembalian wajib diisi."
            );
        }

        return Math.max(
            0,
            ChronoUnit.DAYS.between(
                tanggalRencanaKembali,
                tanggalAktualKembali
            )
        );
    }

    /**
     * Menghitung denda berdasarkan tarif per jam.
     * Karena database hanya menyimpan tanggal,
     * satu hari dianggap 24 jam.
     */
    public BigDecimal hitungDenda(
            LocalDate tanggalRencanaKembali,
            LocalDate tanggalAktualKembali) {

        long hariTerlambat = hitungHariTerlambat(
            tanggalRencanaKembali,
            tanggalAktualKembali
        );

        long jamTerlambat = hariTerlambat * JAM_PER_HARI;

        return DENDA_PER_JAM.multiply(
            BigDecimal.valueOf(jamTerlambat)
        );
    }

    /**
     * Memproses pengembalian kendaraan.
     */
    public boolean prosesPengembalian(
            Penyewaan penyewaan,
            LocalDate tanggalAktualKembali,
            String catatan) throws SQLException {

        if (penyewaan == null) {
            throw new IllegalArgumentException(
                "Data penyewaan wajib dipilih."
            );
        }

        if (tanggalAktualKembali == null) {
            throw new IllegalArgumentException(
                "Tanggal kembali wajib diisi."
            );
        }

        if (tanggalAktualKembali.isBefore(
                penyewaan.getTanggalSewa())) {
            throw new IllegalArgumentException(
                "Tanggal kembali tidak boleh sebelum tanggal sewa."
            );
        }

        BigDecimal denda = hitungDenda(
            penyewaan.getTanggalRencanaKembali(),
            tanggalAktualKembali
        );

        Pengembalian pengembalian = new Pengembalian(
            penyewaan.getIdSewa(),
            tanggalAktualKembali,
            denda,
            catatan
        );

        return pengembalianDAO.simpan(pengembalian);
    }
}
