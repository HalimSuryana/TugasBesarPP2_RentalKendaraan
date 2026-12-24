
package model;

/**
 * Model untuk menampung data akun Petugas.
 */
public class PenggunaAkun {

    private final int idUser;
    private final String username;
    private final String namaLengkap;
    private final String role;
    private final boolean aktif;

    public PenggunaAkun(
            int idUser,
            String username,
            String namaLengkap,
            String role,
            boolean aktif) {

        this.idUser = idUser;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.aktif = aktif;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public boolean isAktif() {
        return aktif;
    }
}
