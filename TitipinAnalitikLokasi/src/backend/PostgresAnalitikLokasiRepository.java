package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class PostgresAnalitikLokasiRepository implements AnalitikLokasiRepository {

    private int scalarInt(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private void upsertPengaturan(Connection con, String kunci, String nilai) throws SQLException {
        String sql = "INSERT INTO pengaturan (kunci, nilai) VALUES (?, ?) " +
                "ON CONFLICT (kunci) DO UPDATE SET nilai = EXCLUDED.nilai";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kunci);
            ps.setString(2, nilai);
            ps.executeUpdate();
        }
    }

    @Override
    public StatistikRingkasan hitungStatistik() {
        StatistikRingkasan stat = new StatistikRingkasan();
        try (Connection con = AnalitikDBHelper.getConnection()) {
            stat.setTotalBarang(scalarInt(con, "SELECT COUNT(*) FROM barang"));
            stat.setBarangSelesai(scalarInt(con, "SELECT COUNT(*) FROM barang WHERE status = 'Selesai'"));
            stat.setTotalFasilitas(scalarInt(con, "SELECT COUNT(*) FROM kerusakan_fasilitas"));
            stat.setFasilitasSelesai(scalarInt(con, "SELECT COUNT(*) FROM kerusakan_fasilitas WHERE status = 'Selesai'"));
            stat.setKlaimPending(scalarInt(con, "SELECT COUNT(*) FROM klaim WHERE status_klaim = 'Diajukan'"));
            stat.setTotalPengguna(scalarInt(con, "SELECT COUNT(*) FROM users"));

            Pengaturan peng = loadPengaturan();
            stat.setTargetSelesai(peng.getTargetSelesai());

            Map<String, Integer> perKategori = new LinkedHashMap<>();
            String sqlKat =
                    "SELECT COALESCE(k.nama_kategori, 'Tanpa Kategori') AS nama, COUNT(*) AS jumlah " +
                    "FROM (SELECT kategori_id FROM barang UNION ALL SELECT kategori_id FROM kerusakan_fasilitas) AS gab " +
                    "LEFT JOIN kategori k ON k.id_kategori = gab.kategori_id " +
                    "GROUP BY k.nama_kategori ORDER BY jumlah DESC";
            try (PreparedStatement ps = con.prepareStatement(sqlKat);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    perKategori.put(rs.getString("nama"), rs.getInt("jumlah"));
                }
            }
            stat.setLaporanPerKategori(perKategori);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung statistik analitik: " + e.getMessage(), e);
        }
        return stat;
    }

    @Override
    public ArrayList<Lokasi> findAllLokasiAktif() {
        ArrayList<Lokasi> daftar = new ArrayList<>();
        Map<Integer, Integer> pemakaianMap = new HashMap<>();
        Map<Integer, Integer> temuanMap = new HashMap<>();

        try (Connection con = AnalitikDBHelper.getConnection()) {
            String sqlBarang = "SELECT lokasi_id, COUNT(*) AS jml FROM barang WHERE lokasi_id IS NOT NULL GROUP BY lokasi_id";
            try (PreparedStatement ps = con.prepareStatement(sqlBarang);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idLok = rs.getInt("lokasi_id");
                    int jml = rs.getInt("jml");
                    temuanMap.put(idLok, jml);
                    pemakaianMap.put(idLok, pemakaianMap.getOrDefault(idLok, 0) + jml);
                }
            }

            String sqlFasilitas = "SELECT lokasi_id, COUNT(*) AS jml FROM kerusakan_fasilitas WHERE lokasi_id IS NOT NULL GROUP BY lokasi_id";
            try (PreparedStatement ps = con.prepareStatement(sqlFasilitas);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idLok = rs.getInt("lokasi_id");
                    int jml = rs.getInt("jml");
                    pemakaianMap.put(idLok, pemakaianMap.getOrDefault(idLok, 0) + jml);
                }
            }

            String sqlLokasi = "SELECT id_lokasi, nama_lokasi, gedung, aktif FROM lokasi WHERE aktif = true ORDER BY id_lokasi ASC";
            try (PreparedStatement ps = con.prepareStatement(sqlLokasi);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Lokasi lok = new Lokasi(
                            rs.getInt("id_lokasi"),
                            rs.getString("nama_lokasi"),
                            rs.getString("gedung"),
                            rs.getBoolean("aktif")
                    );
                    lok.setTotalPemakaian(pemakaianMap.getOrDefault(lok.getIdLokasi(), 0));
                    lok.setJumlahTemuan(temuanMap.getOrDefault(lok.getIdLokasi(), 0));
                    daftar.add(lok);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar lokasi aktif: " + e.getMessage(), e);
        }
        return daftar;
    }

    @Override
    public Lokasi findLokasiById(int idLokasi) {
        String sql = "SELECT id_lokasi, nama_lokasi, gedung, aktif FROM lokasi WHERE id_lokasi = ?";
        try (Connection con = AnalitikDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLokasi);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Lokasi lok = new Lokasi(
                        rs.getInt("id_lokasi"),
                        rs.getString("nama_lokasi"),
                        rs.getString("gedung"),
                        rs.getBoolean("aktif")
                );

                int pemakaian = 0;
                int temuan = 0;

                try (PreparedStatement psB = con.prepareStatement("SELECT COUNT(*) FROM barang WHERE lokasi_id = ?")) {
                    psB.setInt(1, idLokasi);
                    try (ResultSet rsB = psB.executeQuery()) {
                        if (rsB.next()) {
                            temuan = rsB.getInt(1);
                            pemakaian += temuan;
                        }
                    }
                }

                try (PreparedStatement psF = con.prepareStatement("SELECT COUNT(*) FROM kerusakan_fasilitas WHERE lokasi_id = ?")) {
                    psF.setInt(1, idLokasi);
                    try (ResultSet rsF = psF.executeQuery()) {
                        if (rsF.next()) {
                            pemakaian += rsF.getInt(1);
                        }
                    }
                }

                lok.setTotalPemakaian(pemakaian);
                lok.setJumlahTemuan(temuan);
                return lok;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari lokasi: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertLokasi(String namaLokasi, String gedung) {
        String sql = "INSERT INTO lokasi (nama_lokasi, gedung, aktif) VALUES (?, ?, true)";
        try (Connection con = AnalitikDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, namaLokasi);
            ps.setString(2, gedung);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah lokasi: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateLokasi(int idLokasi, String namaLokasi, String gedung) {
        String sql = "UPDATE lokasi SET nama_lokasi = ?, gedung = ? WHERE id_lokasi = ?";
        try (Connection con = AnalitikDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, namaLokasi);
            ps.setString(2, gedung);
            ps.setInt(3, idLokasi);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui lokasi: " + e.getMessage(), e);
        }
    }

    @Override
    public void deactivateLokasi(int idLokasi) {
        String sql = "UPDATE lokasi SET aktif = false WHERE id_lokasi = ?";
        try (Connection con = AnalitikDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLokasi);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menonaktifkan lokasi: " + e.getMessage(), e);
        }
    }

    @Override
    public Pengaturan loadPengaturan() {
        String namaApp = "TITIPIN Campus Care";
        int retensi = 90;
        int target = 85;
        String notif = "Aktif";

        String sql = "SELECT kunci, nilai FROM pengaturan";
        try (Connection con = AnalitikDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kunci = rs.getString("kunci");
                String nilai = rs.getString("nilai");
                if ("nama_aplikasi".equals(kunci) && nilai != null) {
                    namaApp = nilai;
                } else if ("retensi_hari".equals(kunci) && nilai != null) {
                    retensi = Integer.parseInt(nilai.trim());
                } else if ("target_selesai".equals(kunci) && nilai != null) {
                    target = Integer.parseInt(nilai.trim());
                } else if ("notifikasi_email".equals(kunci) && nilai != null) {
                    notif = nilai;
                }
            }
        } catch (SQLException | NumberFormatException e) {
            throw new RuntimeException("Gagal memuat pengaturan: " + e.getMessage(), e);
        }

        return new Pengaturan(namaApp, retensi, target, notif);
    }

    @Override
    public void savePengaturan(Pengaturan pengaturan) {
        try (Connection con = AnalitikDBHelper.getConnection()) {
            upsertPengaturan(con, "nama_aplikasi", pengaturan.getNamaAplikasi());
            upsertPengaturan(con, "retensi_hari", String.valueOf(pengaturan.getRetensiHari()));
            upsertPengaturan(con, "target_selesai", String.valueOf(pengaturan.getTargetSelesai()));
            upsertPengaturan(con, "notifikasi_email", pengaturan.getNotifikasiEmail());
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan pengaturan: " + e.getMessage(), e);
        }
    }
}
