package model;

public class AkunPengguna {

    private int idUser;
    private String username;
    private String namaLengkap;
    private String password;
    private String role;
    private boolean aktif;

    // Constructor kosong
    public AkunPengguna() {
    }

    // Constructor untuk membuat akun
    public AkunPengguna(
            String username,
            String password,
            String role,
            boolean aktif) {

        this.username = username;
        this.password = password;
        this.role = role;
        this.aktif = aktif;
    }

    // Constructor untuk mengambil data Petugas dari database
    public AkunPengguna(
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

    // Constructor lengkap
    public AkunPengguna(
            int idUser,
            String username,
            String namaLengkap,
            String password,
            String role,
            boolean aktif) {

        this.idUser = idUser;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.password = password;
        this.role = role;
        this.aktif = aktif;
    }

    // Getter dan Setter ID
    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    // Getter dan Setter Username
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // Getter dan Setter Nama Lengkap
    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    // Getter dan Setter Password
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Getter dan Setter Role
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // Getter dan Setter Status
    public boolean isAktif() {
        return aktif;
    }

    public boolean getAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return "AkunPengguna{"
                + "idUser=" + idUser
                + ", username='" + username + '\''
                + ", namaLengkap='" + namaLengkap + '\''
                + ", role='" + role + '\''
                + ", aktif=" + aktif
                + '}';
    }
}