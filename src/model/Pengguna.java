package model;

/**
 * Kelas abstrak untuk pengguna aplikasi (abstraksi + enkapsulasi).
 * Admin dan Petugas mewarisi kelas ini dan punya hak menu berbeda (polimorfisme).
 */
public abstract class Pengguna {

    private final int idUser;
    private final String username;
    private final String namaLengkap;

    protected Pengguna(int idUser, String username, String namaLengkap) {
        this.idUser = idUser;
        this.username = username;
        this.namaLengkap = namaLengkap;
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getNamaLengkap() { return namaLengkap; }

    /** Nama peran untuk ditampilkan di antarmuka. */
    public abstract String getPeran();

    /** Daftar menu yang boleh diakses peran ini. */
    public abstract String[] getMenuDiizinkan();
}
