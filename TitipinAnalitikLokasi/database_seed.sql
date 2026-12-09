INSERT INTO pengaturan (kunci, nilai) VALUES
('nama_aplikasi', 'TITIPIN Campus Care'),
('retensi_hari', '90'),
('target_selesai', '85'),
('notifikasi_email', 'Aktif')
ON CONFLICT (kunci) DO NOTHING;

INSERT INTO lokasi (nama_lokasi, gedung, aktif)
SELECT v.nama, v.gedung, true
FROM (VALUES
    ('LKJ 2 (Lab Komputer Jaringan)', 'Lantai 7 Timur'),
    ('LPY 4 (Lab Pemrograman)', 'Lantai 7 Timur'),
    ('R.501', 'Lantai 5 Barat'),
    ('Pos Satpam Utama JTI', 'Lantai 1')
) AS v(nama, gedung)
WHERE NOT EXISTS (
    SELECT 1 FROM lokasi l WHERE l.nama_lokasi = v.nama AND l.gedung = v.gedung
);
