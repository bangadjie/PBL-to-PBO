package backend;

import java.util.ArrayList;

public interface AnalitikLokasiRepository {
    StatistikRingkasan hitungStatistik();

    ArrayList<Lokasi> findAllLokasiAktif();

    Lokasi findLokasiById(int idLokasi);

    void insertLokasi(String namaLokasi, String gedung);

    void updateLokasi(int idLokasi, String namaLokasi, String gedung);

    void deactivateLokasi(int idLokasi);

    Pengaturan loadPengaturan();

    void savePengaturan(Pengaturan pengaturan);
}
