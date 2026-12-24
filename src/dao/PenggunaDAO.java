
package dao;

import java.sql.SQLException;
import java.util.List;

import model.Pengguna;
import model.AkunPengguna;

public interface PenggunaDAO {

    // Login aplikasi
    Pengguna login(String username, String password)
            throws SQLException;

    // Mengambil seluruh akun Petugas
    List<AkunPengguna> ambilSemuaPetugas()
            throws SQLException;

    // Menambahkan akun Petugas
    void tambahPetugas(
            String username,
            String namaLengkap,
            String password
    ) throws SQLException;

    // Mengubah data akun Petugas
    void ubahPetugas(
            int idUser,
            String username,
            String namaLengkap,
            String passwordBaru
    ) throws SQLException;

    // Menonaktifkan akun Petugas
    void nonaktifkanPetugas(int idUser)
            throws SQLException;
}
