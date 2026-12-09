package backend;

import java.io.File;
import java.util.ArrayList;

public class AnalitikLokasiService {
    private final AnalitikLokasiRepository repository;

    public AnalitikLokasiService(AnalitikLokasiRepository repository) {
        this.repository = repository;
    }

    public StatistikRingkasan ambilStatistik() {
        return repository.hitungStatistik();
    }

    public ArrayList<Lokasi> daftarLokasi(LokasiKriteria kriteria) {
        ArrayList<Lokasi> semua = repository.findAllLokasiAktif();
        return kriteria.terapkan(semua);
    }

    public void simpanLokasi(int idLokasi, String namaLokasi, String gedung)
            throws AnalitikLokasiException {
        if (namaLokasi == null || namaLokasi.trim().isEmpty()) {
            throw new AnalitikLokasiException("Nama ruangan / lokasi wajib diisi.");
        }
        String bersihNama = namaLokasi.trim();
        String bersihGedung = (gedung == null || gedung.trim().isEmpty()) ? "-" : gedung.trim();

        if (idLokasi == 0) {
            repository.insertLokasi(bersihNama, bersihGedung);
        } else {
            repository.updateLokasi(idLokasi, bersihNama, bersihGedung);
        }
    }

    public void nonaktifkanLokasi(int idLokasi) throws AnalitikLokasiException {
        Lokasi lok = repository.findLokasiById(idLokasi);
        if (lok == null || !lok.isAktif()) {
            throw new AnalitikLokasiException("Lokasi tidak ditemukan atau sudah dinonaktifkan.");
        }
        if (!lok.bisaDinonaktifkan()) {
            throw new AnalitikLokasiException(
                    "Lokasi \"" + lok.getNamaLokasi() + "\" masih dipakai oleh " +
                    lok.getTotalPemakaian() + " laporan, sehingga tidak bisa dinonaktifkan."
            );
        }
        repository.deactivateLokasi(idLokasi);
    }

    public Pengaturan ambilPengaturan() {
        return repository.loadPengaturan();
    }

    public void simpanPengaturan(String namaAplikasi, String retensiStr, String targetStr, String notifikasiEmail)
            throws AnalitikLokasiException {
        if (namaAplikasi == null || namaAplikasi.trim().isEmpty()) {
            throw new AnalitikLokasiException("Nama aplikasi wajib diisi.");
        }

        int retensiHari;
        int targetSelesai;
        try {
            retensiHari = Integer.parseInt(retensiStr.trim());
            targetSelesai = Integer.parseInt(targetStr.trim());
        } catch (NumberFormatException e) {
            throw new AnalitikLokasiException("Retensi hari dan target penyelesaian harus berupa angka bulat.");
        }

        if (retensiHari < 1) {
            throw new AnalitikLokasiException("Retensi hari minimal 1 hari.");
        }
        if (targetSelesai < 1 || targetSelesai > 100) {
            throw new AnalitikLokasiException("Target penyelesaian harus berada pada rentang 1 sampai 100.");
        }

        String notif = (notifikasiEmail == null || notifikasiEmail.trim().isEmpty()) ? "Aktif" : notifikasiEmail.trim();
        Pengaturan peng = new Pengaturan(namaAplikasi.trim(), retensiHari, targetSelesai, notif);
        repository.savePengaturan(peng);
    }

    public File eksporLaporan(ReportExporter exporter, File fileTujuan, LokasiKriteria kriteria)
            throws AnalitikLokasiException {
        if (exporter == null) {
            throw new AnalitikLokasiException("Format ekspor belum dipilih.");
        }
        if (fileTujuan == null) {
            throw new AnalitikLokasiException("Berkas tujuan ekspor belum ditentukan.");
        }

        File fileFinal = fileTujuan;
        String eks = exporter.getEkstensi().toLowerCase();
        if (!fileFinal.getName().toLowerCase().endsWith("." + eks)) {
            fileFinal = new File(fileFinal.getParentFile(), fileFinal.getName() + "." + eks);
        }

        StatistikRingkasan stat = ambilStatistik();
        ArrayList<Lokasi> lokasiData = daftarLokasi(kriteria);
        exporter.ekspor(fileFinal, stat, lokasiData);
        return fileFinal;
    }
}
