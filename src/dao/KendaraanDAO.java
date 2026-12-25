package dao;

import java.sql.SQLException;
import java.util.List;
import model.Kendaraan;

public interface KendaraanDAO {

    List<Kendaraan> ambilSemua() throws SQLException;

    List<Kendaraan> ambilTersedia() throws SQLException;

    List<Kendaraan> cari(String kataKunci) throws SQLException;

    boolean tambah(Kendaraan kendaraan) throws SQLException;

    boolean ubah(Kendaraan kendaraan) throws SQLException;

    boolean hapus(int idKendaraan) throws SQLException;

    boolean ubahStatus(
        int idKendaraan,
        String status
    ) throws SQLException;

    boolean platSudahDigunakan(
        String plat,
        int idKecuali
    ) throws SQLException;
}