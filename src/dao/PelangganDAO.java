
package dao;

import java.sql.SQLException;
import java.util.List;
import model.Pelanggan;

/**
 * Kontrak akses data pelanggan.
 */
public interface PelangganDAO {

    List<Pelanggan> semua() throws SQLException;

    List<Pelanggan> cari(String kataKunci) throws SQLException;

    void tambah(Pelanggan pelanggan) throws SQLException;

    void ubah(Pelanggan pelanggan) throws SQLException;

    void hapus(int idPelanggan) throws SQLException;
}
