package dao;

import java.sql.SQLException;
import model.Pengguna;

/** Kontrak akses data pengguna (interface). */
public interface PenggunaDAO {

    /**
     * Memeriksa username dan password.
     * @return objek Admin/Petugas bila cocok, null bila salah.
     */
    Pengguna login(String username, String password) throws SQLException;
}
