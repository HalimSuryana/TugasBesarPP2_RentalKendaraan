
package dao;

import java.sql.SQLException;
import model.Pengembalian;

/**
 * Kontrak akses data pengembalian kendaraan.
 */
public interface PengembalianDAO {

    /**
     * Menyimpan data pengembalian kendaraan.
     * Sekaligus menyelesaikan transaksi penyewaan
     * dan mengembalikan status kendaraan menjadi TERSEDIA.
     */
    boolean simpan(Pengembalian pengembalian) throws SQLException;

    /**
     * Mencari data pengembalian berdasarkan ID penyewaan.
     */
    Pengembalian cariByIdSewa(int idSewa) throws SQLException;
}
