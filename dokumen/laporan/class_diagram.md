# Class Diagram - Roda Prima (Kelompok 4)

Diagram ditulis dengan Mermaid, sehingga tampil otomatis sebagai gambar di GitHub.
Kelas yang sudah ada di kode: Pengguna, Admin, Petugas, PenggunaDAO, PenggunaDAOImpl, Koneksi, PasswordUtil, Theme, LoginFrame, MainFrame.
Kelas lain adalah rencana dan akan dibuat di minggu 2 sampai 4. Perbarui diagram ini bila ada perubahan nama atau atribut.

## 1. Model (data dan pewarisan)

```mermaid
classDiagram
    class Pengguna {
        <<abstract>>
        -int idUser
        -String username
        -String namaLengkap
        +getPeran() String
        +getMenuDiizinkan() String[]
    }
    class Admin {
        +getPeran() String
        +getMenuDiizinkan() String[]
    }
    class Petugas {
        +getPeran() String
        +getMenuDiizinkan() String[]
    }
    class Kendaraan {
        <<abstract>>
        -int idKendaraan
        -String plat
        -String merek
        -double hargaPerHari
        -String status
        +hitungHargaSewa(int hari) double
    }
    class Mobil {
        +hitungHargaSewa(int hari) double
    }
    class Motor {
        +hitungHargaSewa(int hari) double
    }
    class Pelanggan {
        -int idPelanggan
        -String nik
        -String nama
        -String noHp
        -String alamat
    }
    class Penyewaan {
        -int idSewa
        -Date tglSewa
        -Date tglRencanaKembali
        -double total
        -String status
    }
    class DetailSewa {
        -int idDetail
        -int durasiHari
        -double subtotal
    }
    class Pengembalian {
        -int idKembali
        -Date tglKembali
        -double denda
        -String catatan
    }
    class Servis {
        -int idServis
        -Date tglMasuk
        -Date tglSelesai
        -double biaya
        -String keterangan
    }

    Pengguna <|-- Admin
    Pengguna <|-- Petugas
    Kendaraan <|-- Mobil
    Kendaraan <|-- Motor
    Penyewaan "1" *-- "1..*" DetailSewa : memiliki
    DetailSewa "*" --> "1" Kendaraan : menyewa
    Penyewaan "*" --> "1" Pelanggan : dibuat oleh
    Penyewaan "*" --> "1" Pengguna : diproses oleh
    Pengembalian "1" --> "1" Penyewaan : menutup
    Servis "*" --> "1" Kendaraan : untuk
```

## 2. Pola lapisan (contoh modul Kendaraan)

Semua modul memakai pola yang sama: view memanggil DAO, DAO memakai Koneksi untuk ke database.
View tidak boleh berisi SQL. Semua SQL ada di kelas DAO.

```mermaid
classDiagram
    class MainFrame
    class PanelKendaraan
    class Validator
    class KendaraanDAO {
        <<interface>>
        +tambah(k) void
        +ubah(k) void
        +hapus(id) void
        +cari(kataKunci) List
    }
    class KendaraanDAOImpl
    class Koneksi {
        +getConnection() Connection
    }

    MainFrame o-- PanelKendaraan
    PanelKendaraan ..> Validator : cek input
    PanelKendaraan ..> KendaraanDAO : memanggil
    KendaraanDAO <|.. KendaraanDAOImpl
    KendaraanDAOImpl ..> Koneksi : ke database
```

## 3. Alur login (sudah ada di kode)

```mermaid
classDiagram
    class LoginFrame
    class MainFrame
    class PenggunaDAO {
        <<interface>>
        +login(username, password) Pengguna
    }
    class PenggunaDAOImpl
    class PasswordUtil {
        +hash(salt, password) String
        +cocok(salt, password, hash) boolean
    }
    class Koneksi

    LoginFrame ..> PenggunaDAO : memanggil
    PenggunaDAO <|.. PenggunaDAOImpl
    PenggunaDAOImpl ..> PasswordUtil : cek hash
    PenggunaDAOImpl ..> Koneksi : ke database
    LoginFrame --> MainFrame : membuka
```

## 4. Modul lain mengikuti pola yang sama

| Modul | View | DAO (interface dan Impl) | Service (opsional) |
| --- | --- | --- | --- |
| Pelanggan | PanelPelanggan | PelangganDAO, PelangganDAOImpl | - |
| Servis | PanelServis | ServisDAO, ServisDAOImpl | - |
| Penyewaan | PanelPenyewaan | PenyewaanDAO, PenyewaanDAOImpl | SewaService |
| Pengembalian | PanelPengembalian | PengembalianDAO, PengembalianDAOImpl | PengembalianService |
| Laporan | PanelLaporan | LaporanDAO, LaporanDAOImpl | - |

Semua DAO memakai Koneksi. Semua form yang menerima input memakai Validator.
