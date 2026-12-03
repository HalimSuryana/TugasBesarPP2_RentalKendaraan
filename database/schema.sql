-- Roda Prima - Skema database (MySQL via Laragon)
-- Impor: buka HeidiSQL / phpMyAdmin Laragon, lalu jalankan file ini.

DROP DATABASE IF EXISTS roda_prima;
CREATE DATABASE roda_prima CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE roda_prima;

CREATE TABLE users (
    id_user       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    nama_lengkap  VARCHAR(80)  NOT NULL,
    password_hash CHAR(64)     NOT NULL,
    salt          VARCHAR(16)  NOT NULL,
    role          ENUM('ADMIN','PETUGAS') NOT NULL,
    aktif         TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nik          CHAR(16)     NOT NULL UNIQUE,
    nama         VARCHAR(80)  NOT NULL,
    no_hp        VARCHAR(15)  NOT NULL,
    alamat       VARCHAR(200) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE kendaraan (
    id_kendaraan   INT AUTO_INCREMENT PRIMARY KEY,
    plat           VARCHAR(12)  NOT NULL UNIQUE,
    merek          VARCHAR(40)  NOT NULL,
    jenis          ENUM('MOBIL','MOTOR') NOT NULL,
    harga_per_hari DECIMAL(12,2) NOT NULL CHECK (harga_per_hari > 0),
    status         ENUM('TERSEDIA','DISEWA','SERVIS') NOT NULL DEFAULT 'TERSEDIA'
) ENGINE=InnoDB;

-- Tabel transaksi: header
CREATE TABLE penyewaan (
    id_sewa             INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan        INT  NOT NULL,
    id_user             INT  NOT NULL,
    tgl_sewa            DATE NOT NULL,
    tgl_rencana_kembali DATE NOT NULL,
    total               DECIMAL(14,2) NOT NULL DEFAULT 0,
    status              ENUM('BERJALAN','SELESAI') NOT NULL DEFAULT 'BERJALAN',
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    FOREIGN KEY (id_user)      REFERENCES users(id_user)
) ENGINE=InnoDB;

-- Tabel transaksi: detail
CREATE TABLE detail_sewa (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    id_sewa      INT NOT NULL,
    id_kendaraan INT NOT NULL,
    durasi_hari  INT NOT NULL CHECK (durasi_hari > 0),
    subtotal     DECIMAL(14,2) NOT NULL,
    FOREIGN KEY (id_sewa)      REFERENCES penyewaan(id_sewa),
    FOREIGN KEY (id_kendaraan) REFERENCES kendaraan(id_kendaraan)
) ENGINE=InnoDB;

CREATE TABLE pengembalian (
    id_kembali  INT AUTO_INCREMENT PRIMARY KEY,
    id_sewa     INT  NOT NULL UNIQUE,
    tgl_kembali DATE NOT NULL,
    denda       DECIMAL(12,2) NOT NULL DEFAULT 0,
    catatan     VARCHAR(200),
    FOREIGN KEY (id_sewa) REFERENCES penyewaan(id_sewa)
) ENGINE=InnoDB;

CREATE TABLE servis (
    id_servis    INT AUTO_INCREMENT PRIMARY KEY,
    id_kendaraan INT  NOT NULL,
    tgl_masuk    DATE NOT NULL,
    tgl_selesai  DATE NULL,
    biaya        DECIMAL(12,2) NOT NULL DEFAULT 0,
    keterangan   VARCHAR(200) NOT NULL,
    FOREIGN KEY (id_kendaraan) REFERENCES kendaraan(id_kendaraan)
) ENGINE=InnoDB;

-- ===== Data uji (sintetis) =====
-- Akun dummy: admin / admin123 dan petugas / petugas123
-- hash = SHA-256(salt + password), huruf kecil heksadesimal
INSERT INTO users (username, nama_lengkap, password_hash, salt, role) VALUES
('admin',   'Administrator',  '9670685e76ffa9e70e7bdcb8eac9e613d6b8168119b0e134d4979a6c0f747a00', 'a1f3c9d2', 'ADMIN'),
('petugas', 'Petugas Rental', 'f5ddac42c0c60d225cc67c81ecefdbc5bca69ff746dd9e6bb1844b4387491459', 'b7e45a10', 'PETUGAS');

INSERT INTO pelanggan (nik, nama, no_hp, alamat) VALUES
('3273010101900001', 'Rizky Pratama',  '081200000001', 'Jl. Dago No. 10, Bandung'),
('3273010202910002', 'Sinta Maharani', '081200000002', 'Jl. Setiabudi No. 22, Bandung'),
('3273010303920003', 'Budi Hartono',   '081200000003', 'Jl. Cihampelas No. 5, Bandung');

INSERT INTO kendaraan (plat, merek, jenis, harga_per_hari, status) VALUES
('D 1234 AB', 'Toyota Avanza',  'MOBIL', 350000, 'TERSEDIA'),
('D 5678 CD', 'Honda Brio',     'MOBIL', 300000, 'TERSEDIA'),
('D 9012 EF', 'Daihatsu Xenia', 'MOBIL', 330000, 'TERSEDIA'),
('D 3456 GH', 'Honda Vario',    'MOTOR',  80000, 'TERSEDIA'),
('D 7890 IJ', 'Yamaha NMAX',    'MOTOR', 120000, 'TERSEDIA');
