package model;

public class Admin extends Pengguna {

    public Admin(int idUser, String username, String namaLengkap) {
        super(idUser, username, namaLengkap);
    }

    @Override
    public String getPeran() { return "Admin"; }

    @Override
    public String[] getMenuDiizinkan() {
        return new String[] {"Dashboard", "Kendaraan", "Pelanggan", "Penyewaan",
                             "Pengembalian", "Servis", "Laporan", "Pengguna"};
    }
}
