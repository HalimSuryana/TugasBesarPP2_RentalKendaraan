# Roda Prima - Aplikasi Desktop Rental Kendaraan

Proyek Akhir IF21W0508 Praktikum Pemrograman II - Kelompok 4

| Nama | NIM | GitHub |
| Halim Suryana | [243040051] | [halimsuryana] |
| Fadli | [243040042] | [Fadlimnata] | Berhasil menjalankan aplikasi dan login admin |
| Ega | [243040057] | [egamahendra123] |	B-09 Setup lokal, clone repository, konfigurasi database, menjalankan aplikasi, 
| Zildan | [243040065] | [zildanmajidaminuddin] |B-10 – Setup lokal: clone, jalankan aplikasi, dan commit pertama. |B-14 – Rancang wireframe semua form.

## Deskripsi kasus
Aplikasi desktop untuk mengelola penyewaan kendaraan. Dua peran: Admin dan Petugas.
Empat proses saling terkait: pendaftaran pelanggan, penyewaan, pengembalian, dan servis kendaraan.

## Lingkungan
| Komponen | Versi |
| --- | --- |
| JDK | 25.0.5 |
| IDE | Visual Studio Code |
| Laragon | 6.0 |
| MySQL | 8.0.30 |
| MySQL Connector/J | 26.10.0 |

## Cara menjalankan
1. Jalankan Laragon, klik **Start All** (MySQL harus hidup).
2. Impor `database/schema.sql` lewat HeidiSQL atau phpMyAdmin Laragon.
3. Salin `db.properties.example` menjadi `db.properties`, lalu sesuaikan user dan password MySQL.
4. Buka proyek di IDE, tambahkan MySQL Connector/J (file .jar) ke Libraries.
5. Jalankan kelas `Main`.

## Akun dummy untuk pengujian
| Username | Password | Peran |
| --- | --- | --- |
| admin | admin123 | Admin |
| petugas | petugas123 | Petugas |

## Struktur paket
`model` (kelas data), `dao` (akses data, PreparedStatement), `view` (Swing), `util` (koneksi, tema, hash), `report` (laporan, dibuat nanti).
## Panduan Integrasi Panel Anggota

Setiap anggota kelompok yang membuat modul atau halaman baru wajib mendaftarkan panelnya ke dalam `MainFrame.java`.

Tujuannya agar halaman yang dibuat dapat ditampilkan melalui sistem navigasi aplikasi menggunakan `CardLayout`.

### 1. Membuat panel

Buat file Java sesuai modul masing-masing di dalam folder `src/view`.

Contoh:
- `PanelKendaraan.java`
- `PanelPelanggan.java`

### 2. Mendaftarkan panel

Gunakan method `daftarPanel()` untuk mendaftarkan panel ke dalam aplikasi.

Contoh kode:

```java
daftarPanel("kendaraan", new PanelKendaraan());
daftarPanel("pelanggan", new PanelPelanggan());
```

Keterangan:
- `"kendaraan"` adalah nama identitas panel.
- `new PanelKendaraan()` adalah objek halaman kendaraan.
- `"pelanggan"` adalah nama identitas panel.
- `new PanelPelanggan()` adalah objek halaman pelanggan.

### 3. Menampilkan panel

Untuk menampilkan halaman yang sudah didaftarkan, gunakan:

```java
tampilkanPanel("kendaraan");
```

atau:

```java
tampilkanPanel("pelanggan");
```

### 4. Ketentuan integrasi

1. Setiap anggota bertanggung jawab membuat panel sesuai modulnya.
2. Semua panel diletakkan di package `view`.
3. Nama panel harus unik.
4. Panel harus didaftarkan sebelum ditampilkan.
5. Integrasi dilakukan melalui `MainFrame.java` agar struktur aplikasi tetap terorganisasi.