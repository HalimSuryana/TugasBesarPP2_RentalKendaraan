package model;

public class Petugas extends Pengguna {

    public Petugas(int idUser, String username, String namaLengkap) {
        super(idUser, username, namaLengkap);
    }

    @Override
    public String getPeran() { return "Petugas"; }

    @Override
    public String[] getMenuDiizinkan() {
        return new String[] {"Dashboard", "Kendaraan", "Pelanggan", "Penyewaan", "Pengembalian"};
    }
}
