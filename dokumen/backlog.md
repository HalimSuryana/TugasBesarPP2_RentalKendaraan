# Backlog Proyek Akhir - Kelompok 4 (Roda Prima)

Aplikasi desktop rental kendaraan (Java Swing, JDBC, MySQL).
Repo: TugasBesarPP2_RentalKendaraan

## Anggota dan Pembagian

| Anggota | Username GitHub | Jumlah Issue |
|---|---|---|
| Halim | HalimSuryana | 21 |
| Fadli | Fadlimnata | 13 |
| Ega | egamahendra123 | 12 |
| Zildan | Zildanmajidaminuddin | 13 |
| **Total** | | **59** |

## Jadwal (Milestone)

| Milestone | Tanggal | Fokus |
|---|---|---|
| Minggu 1 | 5-11 Des 2026 | Persiapan, setup semua anggota, dokumen awal |
| Minggu 2 | 12-18 Des 2026 | Fondasi dan modul dasar (Kendaraan dan Pelanggan) |
| Minggu 3 | 19-25 Des 2026 | Proses transaksi (Penyewaan, Servis, Pengembalian) |
| Minggu 4 | 26 Des 2026 - 1 Jan 2027 | Laporan, dashboard, pengguna, penyempurnaan |
| Minggu 5 | 2-8 Jan 2027 | Pengujian, laporan, video, pengumpulan |

Keterangan status: Selesai / Dikerjakan / Belum

## Minggu 1 (tenggat 11 Des 2026)

| No | Tugas | Penanggung Jawab | Label | Fitur | Status |
|---|---|---|---|---|---|
| 1 | Buat repo GitHub, .gitignore, dan README awal | Halim | setup | - | Selesai |
| 2 | Tema Rental Kendaraan disetujui aslab | Halim | dokumen | - | Selesai |
| 3 | Lengkapi README (NIM, versi tools, akun dummy) dan push | Halim | setup | - | Belum |
| 4 | Pulihkan db.properties.example dan tambah berkas pengumpulan | Halim | setup | - | Belum |
| 5 | Gambar class diagram | Halim | dokumen | - | Belum |
| 6 | Tulis Bab I Pendahuluan | Halim | dokumen | - | Dikerjakan |
| 7 | Finalisasi backlog dan pembagian modul bersama grup | Halim | dokumen | - | Dikerjakan |
| 8 | Setup lokal: clone, jalankan aplikasi, commit pertama | Fadli | setup | F1 | Belum |
| 9 | Setup lokal: clone, jalankan aplikasi, commit pertama | Ega | setup | F1 | Belum |
| 10 | Setup lokal: clone, jalankan aplikasi, commit pertama | Zildan | setup | F1 | Belum |
| 11 | Gambar ERD dari schema.sql | Fadli | database | F3 | Belum |
| 12 | Tulis Bab II Landasan Teori | Fadli | dokumen | - | Belum |
| 13 | Tulis proposal dan analisis kebutuhan | Ega | dokumen | - | Belum |
| 14 | Rancang wireframe semua form | Zildan | dokumen | - | Belum |

## Minggu 2 (tenggat 18 Des 2026)

| No | Tugas | Penanggung Jawab | Label | Fitur | Status |
|---|---|---|---|---|---|
| 15 | Skema database dan data uji | Halim | database | F3 | Selesai |
| 16 | Koneksi database, hash password, dan tema | Halim | fitur | F1 | Selesai |
| 17 | Login berperan (Admin dan Petugas) dan MainFrame | Halim | fitur | F1 | Selesai |
| 18 | Buat Validator di paket util | Halim | fitur | F4 | Belum |
| 19 | Siapkan MainFrame untuk pendaftaran panel modul | Halim | fitur | - | Belum |
| 20 | Tulis Bab III Perancangan | Halim | dokumen | - | Belum |
| 21 | Model Kendaraan (abstract), Mobil, dan Motor | Fadli | fitur | F3 | Belum |
| 22 | KendaraanDAO dan implementasinya | Fadli | fitur | F3 | Belum |
| 23 | PanelKendaraan: tabel dan form CRUD | Fadli | fitur | F4 | Belum |
| 24 | Model Pelanggan dan PelangganDAO | Ega | fitur | F3 | Belum |
| 25 | PanelPelanggan (P1): CRUD dan pencarian | Ega | fitur | F2 | Belum |
| 26 | Rancang query laporan dan data uji transaksi | Zildan | database | F6 | Belum |
| 27 | Model Pengembalian dan PengembalianDAO | Zildan | fitur | F3 | Belum |

## Minggu 3 (tenggat 25 Des 2026)

| No | Tugas | Penanggung Jawab | Label | Fitur | Status |
|---|---|---|---|---|---|
| 28 | Integrasi modul ke MainFrame dan review kode teman | Halim | fitur | - | Belum |
| 29 | Perbarui backlog dan log kontribusi minggu 1-3 | Ega | dokumen | - | Belum |
| 30 | Servis kendaraan (P4) | Fadli | fitur | F2 | Belum |
| 31 | Pencarian kendaraan (F5) | Fadli | fitur | F5 | Belum |
| 32 | Model Penyewaan, DetailSewa, dan PenyewaanDAO | Ega | fitur | F3 | Belum |
| 33 | PanelPenyewaan (P2) | Ega | fitur | F2 | Belum |
| 34 | PengembalianService: hitung denda | Zildan | fitur | F2 | Belum |
| 35 | PanelPengembalian (P3) | Zildan | fitur | F2 | Belum |
| 36 | Pencarian penyewaan aktif | Zildan | fitur | F5 | Belum |

## Minggu 4 (tenggat 1 Jan 2027)

| No | Tugas | Penanggung Jawab | Label | Fitur | Status |
|---|---|---|---|---|---|
| 37 | Dashboard terhubung ke database | Halim | fitur | - | Belum |
| 38 | Menu Pengguna (Admin): kelola user | Halim | fitur | F1 | Belum |
| 39 | Audit aturan teknis seluruh kode | Halim | pengujian | - | Belum |
| 40 | SwingWorker dan validasi modul Kendaraan dan Servis | Fadli | fitur | F4 | Belum |
| 41 | SwingWorker dan validasi modul Pelanggan dan Penyewaan | Ega | fitur | F4 | Belum |
| 42 | Tulis Bab IV Implementasi | Ega | dokumen | - | Belum |
| 43 | Laporan penyewaan berparameter | Zildan | fitur | F6 | Belum |
| 44 | Pratinjau dan cetak laporan | Zildan | fitur | F6 | Belum |

## Minggu 5 (tenggat 8 Jan 2027)

| No | Tugas | Penanggung Jawab | Label | Fitur | Status |
|---|---|---|---|---|---|
| 45 | Uji F1 dan F4: UJ-01 sampai UJ-04 | Halim | pengujian | F1, F4 | Belum |
| 46 | Finalisasi laporan PDF, lampiran, dan sumber rujukan | Halim | dokumen | - | Belum |
| 47 | Paket pengumpulan: README final, riwayat repo, zip | Halim | setup | - | Belum |
| 48 | Tulis refleksi individu Halim | Halim | dokumen | - | Belum |
| 49 | Uji F5 dan F4: UJ-05 sampai UJ-08 | Fadli | pengujian | F4, F5 | Belum |
| 50 | Perbaiki bug hasil pengujian dan uji ulang | Fadli | pengujian | - | Belum |
| 51 | Tulis refleksi individu Fadli | Fadli | dokumen | - | Belum |
| 52 | Uji F2: UJ-09 dan UJ-10 | Ega | pengujian | F2 | Belum |
| 53 | Buat slide presentasi | Ega | dokumen | - | Belum |
| 54 | Tulis refleksi individu Ega | Ega | dokumen | - | Belum |
| 55 | Uji F2 dan F6: UJ-11 dan UJ-12 | Zildan | pengujian | F2, F6 | Belum |
| 56 | Tulis Bab V Pengujian dan pembahasan | Zildan | dokumen | - | Belum |
| 57 | Rekam video demo 10-20 menit dan unggah ke YouTube | Zildan | dokumen | - | Belum |
| 58 | Tulis refleksi individu Zildan | Zildan | dokumen | - | Belum |
| 59 | Tulis Bab VI dan VII bersama kelompok | Fadli | dokumen | - | Belum |

## Persetujuan Pembagian Tugas

| Anggota | Setuju | Tanggal | Catatan |
|---|---|---|---|
| Halim | | | |
| Fadli | | | |
| Ega | | | |
| Zildan | | | |

## Riwayat Perubahan Pembagian

| Tanggal | No Issue | Perubahan | Alasan |
|---|---|---|---|
| | | | |
