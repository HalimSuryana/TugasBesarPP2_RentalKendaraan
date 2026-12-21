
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

    /** Daftar seluruh penyewaan. */
    List<Object[]> ambilSemua() throws SQLException;

    /**
     * Mengambil daftar penyewaan yang masih berjalan.
     */
    List<Object[]> ambilPenyewaanBerjalan() throws SQLException;

    /**
     * Mencari penyewaan berjalan berdasarkan nama pelanggan
     * atau plat kendaraan.
     */
    List<Object[]> cariPenyewaanBerjalan(String kataKunci)
            throws SQLException;

    /**
     * Mengambil satu penyewaan yang masih berjalan berdasarkan ID.
     */
    Penyewaan cariPenyewaanBerjalan(int idSewa)
            throws SQLException;
}
