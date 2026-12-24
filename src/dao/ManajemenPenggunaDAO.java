package dao;

import java.sql.SQLException;
import java.util.List;

import model.AkunPengguna;

public interface ManajemenPenggunaDAO {

    // ==========================================
    // 1. TAMBAH PENGGUNA
    // ==========================================

    void tambahPengguna(AkunPengguna pengguna)
            throws SQLException;


    // ==========================================
    // 2. UBAH PENGGUNA
    // ==========================================

    void ubahPengguna(AkunPengguna pengguna)
            throws SQLException;


    // ==========================================
    // 3. NONAKTIFKAN PENGGUNA
    // ==========================================

    void nonaktifkanPengguna(int idUser)
            throws SQLException;


    // ==========================================
    // 4. VALIDASI USERNAME UNIK
    // ==========================================

    boolean usernameSudahAda(String username)
            throws SQLException;


    // ==========================================
    // 5. VALIDASI USERNAME SAAT UPDATE
    // ==========================================

    boolean usernameSudahAdaSelainId(
            String username,
            int idUser
    ) throws SQLException;


    // ==========================================
    // 6. AMBIL DAFTAR PENGGUNA
    // ==========================================

    List<AkunPengguna> ambilSemuaPengguna()
            throws SQLException;

}