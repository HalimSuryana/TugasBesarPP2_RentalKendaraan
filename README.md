# Roda Prima - Aplikasi Desktop Rental Kendaraan

Proyek Akhir IF21W0508 Praktikum Pemrograman II - Kelompok 4

| Nama | NIM | GitHub |
| --- | --- | --- |
| Halim | [NIM] | [username] |
| Fadli | [NIM] | [username] |
| Ega | [NIM] | [username] |
| Zildan | [NIM] | [username] |

## Deskripsi kasus
Aplikasi desktop untuk mengelola penyewaan kendaraan. Dua peran: Admin dan Petugas.
Empat proses saling terkait: pendaftaran pelanggan, penyewaan, pengembalian, dan servis kendaraan.

## Lingkungan
| Komponen | Versi |
| --- | --- |
| JDK | [isi, mis. 21] |
| IDE | [isi, mis. Visual Studio Code] |
| Laragon | [isi] |
| MySQL | [isi] |
| MySQL Connector/J | [isi] |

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
