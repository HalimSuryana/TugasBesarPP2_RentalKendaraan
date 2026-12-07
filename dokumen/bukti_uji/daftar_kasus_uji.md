# Daftar Kasus Uji – Roda Prima

Lingkungan: JDK 25.0.5, VS Code, MySQL 8.0.30 (Laragon), Connector/J 26.10.0.
Versi kode: (isi hash commit saat pengujian, dari `git log --oneline -1`)
Simpan screenshot tiap kasus di folder ini dengan nama sesuai ID (mis. `UJ-01.png`).

| ID | Fitur | Jenis | Skenario | Input | Hasil harapan | Hasil aktual | Status | Bukti |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| UJ-01 | F1 | Normal | Login Admin | admin / admin123 | Masuk, sidebar 8 menu | | Belum | UJ-01.png |
| UJ-02 | F1 | Normal | Login Petugas | petugas / petugas123 | Masuk, sidebar 5 menu | | Belum | UJ-02.png |
| UJ-03 | F1 | Masukan salah | Password salah | admin / salah123 | Ditolak, muncul pesan salah | | Belum | UJ-03.png |
| UJ-04 | F4 | Masukan salah | Kolom login kosong | username kosong | Pesan "wajib diisi" | | Belum | UJ-04.png |
| UJ-05 | F3 | Normal | Tambah kendaraan valid | Plat D 2468 KL, Toyota Rush, MOBIL, 360000 | Tersimpan, tampil di tabel | | Belum | UJ-05.png |
| UJ-06 | F4 | Masukan salah | Plat ganda | Plat D 1234 AB | Ditolak, pesan plat sudah terdaftar | | Belum | UJ-06.png |
| UJ-07 | F4 | Batas | Harga nol atau negatif | Harga 0 dan -1000 | Ditolak, pesan harga harus positif | | Belum | UJ-07.png |
| UJ-08 | F5 | Normal | Cari kendaraan | Kata kunci "Avanza" | Hanya data sesuai yang tampil | | Belum | UJ-08.png |
| UJ-09 | F2 | Lintas modul | Sewa kendaraan (P2) | Pelanggan + kendaraan Tersedia | Penyewaan dan detail tercatat, status kendaraan jadi Disewa | | Belum | UJ-09.png |
| UJ-10 | F2 | Lintas modul | Kendaraan servis (P4) lalu coba disewa | Kendaraan berstatus Servis | Tidak muncul di pilihan sewa | | Belum | UJ-10.png |
| UJ-11 | F2 | Lintas modul | Pengembalian terlambat (P3) | Tanggal kembali lewat rencana | Denda terhitung, kendaraan jadi Tersedia | | Belum | UJ-11.png |
| UJ-12 | F6 | Normal | Laporan berparameter | Rentang tanggal + jenis | Pratinjau benar, total sesuai, bisa dicetak | | Belum | UJ-12.png |

Catatan perbaikan (jika ada kasus gagal): tulis kasus, penyebab, perbaikan, dan hasil uji ulang.
