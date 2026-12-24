package dao;

import java.sql.SQLException;
import java.util.List;

import model.PenggunaAkun;

public interface ManajemenPetugasDAO {

    List<PenggunaAkun> ambilSemuaPetugas()
            throws SQLException;

    void tambahPetugas(
            String username,
            String namaLengkap,
            String password)
            throws SQLException;

    void ubahPetugas(
            int idUser,
            String username,
            String namaLengkap)
            throws SQLException;

    void ubahPasswordPetugas(
            int idUser,
            String passwordBaru)
            throws SQLException;

    void nonaktifkanPetugas(int idUser)
            throws SQLException;

    boolean usernameSudahDigunakan(
            String username,
            int idUser)
            throws SQLException;
}