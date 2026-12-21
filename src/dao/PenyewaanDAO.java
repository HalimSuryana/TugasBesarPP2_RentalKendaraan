package dao;

import java.sql.SQLException;
import java.util.List;
import model.Kendaraan;
import model.Penyewaan;

/**
 * Kontrak akses data penyewaan.
 */
public interface PenyewaanDAO {

    /** Mengambil kendaraan yang boleh dipilih (status TERSEDIA). */
    List<Kendaraan> ambilKendaraanTersedia() throws SQLException;

    /**
     * Menyimpan header dan detail dalam satu transaksi,
     * sekaligus mengubah status kendaraan menjadi DISEWA.
     */
    void simpan(Penyewaan penyewaan) throws SQLException;

    /** Daftar penyewaan untuk ditampilkan di tabel. */
    List<Object[]> ambilSemua() throws SQLException;

    /**
     * Mengambil daftar penyewaan yang masih berjalan.
     * Data: ID, pelanggan, kendaraan, tanggal sewa,
     * dan tanggal rencana kembali.
     */
    List<Object[]> ambilPenyewaanBerjalan() throws SQLException;

    /**
     * Mengambil satu penyewaan yang masih berjalan berdasarkan ID.
     */
    model.Penyewaan cariPenyewaanBerjalan(int idSewa)
            throws SQLException;
}