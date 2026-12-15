
USE roda_prima;

-- ==========================================
-- B-26: DATA UJI TRANSAKSI PENYEWAAN
-- ==========================================

-- Ambil ID data yang sudah tersedia
SET @pelanggan1 = (
    SELECT id_pelanggan FROM pelanggan
    WHERE nik = '3273010101900001'
);

SET @pelanggan2 = (
    SELECT id_pelanggan FROM pelanggan
    WHERE nik = '3273010202910002'
);

SET @admin = (
    SELECT id_user FROM users
    WHERE username = 'admin'
);

SET @petugas = (
    SELECT id_user FROM users
    WHERE username = 'petugas'
);

SET @mobil1 = (
    SELECT id_kendaraan FROM kendaraan
    WHERE plat = 'D 1234 AB'
);

SET @mobil2 = (
    SELECT id_kendaraan FROM kendaraan
    WHERE plat = 'D 5678 CD'
);

-- ==========================================
-- 1. TRANSAKSI SELESAI (SUDAH DIKEMBALIKAN)
-- ==========================================

INSERT INTO penyewaan (
    id_pelanggan,
    id_user,
    tgl_sewa,
    tgl_rencana_kembali,
    total,
    status
)
SELECT
    @pelanggan1,
    @admin,
    '2026-11-01',
    '2026-11-03',
    700000,
    'SELESAI'
WHERE @pelanggan1 IS NOT NULL
  AND @admin IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM penyewaan
      WHERE id_pelanggan = @pelanggan1
        AND tgl_sewa = '2026-11-01'
  );

SET @sewa1 = (
    SELECT id_sewa FROM penyewaan
    WHERE id_pelanggan = @pelanggan1
      AND tgl_sewa = '2026-11-01'
    LIMIT 1
);

-- Detail kendaraan transaksi pertama
INSERT INTO detail_sewa (
    id_sewa,
    id_kendaraan,
    durasi_hari,
    subtotal
)
SELECT @sewa1, @mobil1, 2, 700000
WHERE @sewa1 IS NOT NULL
  AND @mobil1 IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM detail_sewa
      WHERE id_sewa = @sewa1
        AND id_kendaraan = @mobil1
  );

-- Catat pengembalian transaksi pertama
INSERT INTO pengembalian (
    id_sewa,
    tgl_kembali,
    denda,
    catatan
)
SELECT
    @sewa1,
    '2026-11-04',
    50000,
    'Terlambat satu hari'
WHERE @sewa1 IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM pengembalian
      WHERE id_sewa = @sewa1
  );

-- ==========================================
-- 2. TRANSAKSI BERJALAN
-- ==========================================

INSERT INTO penyewaan (
    id_pelanggan,
    id_user,
    tgl_sewa,
    tgl_rencana_kembali,
    total,
    status
)
SELECT
    @pelanggan2,
    @petugas,
    '2026-12-14',
    '2026-12-17',
    900000,
    'BERJALAN'
WHERE @pelanggan2 IS NOT NULL
  AND @petugas IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM penyewaan
      WHERE id_pelanggan = @pelanggan2
        AND tgl_sewa = '2026-12-14'
  );

SET @sewa2 = (
    SELECT id_sewa FROM penyewaan
    WHERE id_pelanggan = @pelanggan2
      AND tgl_sewa = '2026-12-14'
    LIMIT 1
);

INSERT INTO detail_sewa (
    id_sewa,
    id_kendaraan,
    durasi_hari,
    subtotal
)
SELECT @sewa2, @mobil2, 3, 900000
WHERE @sewa2 IS NOT NULL
  AND @mobil2 IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM detail_sewa
      WHERE id_sewa = @sewa2
        AND id_kendaraan = @mobil2
  );

UPDATE kendaraan
SET status = 'DISEWA'
WHERE id_kendaraan = @mobil2
  AND @sewa2 IS NOT NULL;

-- ==========================================
-- 3. QUERY LAPORAN PENDAPATAN DAN DENDA
-- ==========================================

SELECT
    (
        SELECT COALESCE(SUM(total), 0)
        FROM penyewaan
        WHERE status = 'SELESAI'
    ) AS total_pendapatan,

    (
        SELECT COALESCE(SUM(denda), 0)
        FROM pengembalian
    ) AS total_denda,

    (
        SELECT COALESCE(SUM(total), 0)
        FROM penyewaan
        WHERE status = 'SELESAI'
    ) +
    (
        SELECT COALESCE(SUM(denda), 0)
        FROM pengembalian
    ) AS total_pendapatan_dan_denda;

-- ==========================================
-- 4. QUERY DETAIL LAPORAN PENYEWAAN
-- ==========================================

SELECT
    ps.id_sewa,
    p.nama AS nama_pelanggan,
    u.nama_lengkap AS petugas,
    ps.tgl_sewa,
    ps.tgl_rencana_kembali,
    ps.total,
    ps.status,
    pg.tgl_kembali,
    COALESCE(pg.denda, 0) AS denda,
    pg.catatan
FROM penyewaan ps
JOIN pelanggan p
    ON ps.id_pelanggan = p.id_pelanggan
JOIN users u
    ON ps.id_user = u.id_user
LEFT JOIN pengembalian pg
    ON ps.id_sewa = pg.id_sewa
ORDER BY ps.id_sewa DESC;

-- ==========================================
-- 5. QUERY CEK KETERLAMBATAN
-- ==========================================

SELECT
    ps.id_sewa,
    p.nama AS nama_pelanggan,
    ps.tgl_rencana_kembali,
    pg.tgl_kembali,
    GREATEST(
        DATEDIFF(pg.tgl_kembali, ps.tgl_rencana_kembali),
        0
    ) AS hari_terlambat,
    pg.denda
FROM pengembalian pg
JOIN penyewaan ps
    ON pg.id_sewa = ps.id_sewa
JOIN pelanggan p
    ON ps.id_pelanggan = p.id_pelanggan;
