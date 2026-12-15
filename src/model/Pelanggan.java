
package model;

/**
 * Model data pelanggan rental kendaraan.
 * Menggunakan enkapsulasi melalui atribut private
 * dan getter/setter.
 */
public class Pelanggan {

    private int idPelanggan;
    private String nik;
    private String nama;
    private String noHp;
    private String alamat;

    public Pelanggan(
            int idPelanggan,
            String nik,
            String nama,
            String noHp,
            String alamat) {

        this.idPelanggan = idPelanggan;
        this.nik = nik;
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public Pelanggan(
            String nik,
            String nama,
            String noHp,
            String alamat) {

        this(0, nik, nama, noHp, alamat);
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}
