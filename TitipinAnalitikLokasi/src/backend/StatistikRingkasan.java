package backend;

import java.util.LinkedHashMap;
import java.util.Map;

public class StatistikRingkasan {
    private int totalBarang;
    private int barangSelesai;
    private int totalFasilitas;
    private int fasilitasSelesai;
    private int klaimPending;
    private int totalPengguna;
    private int targetSelesai;
    private Map<String, Integer> laporanPerKategori;

    public StatistikRingkasan() {
        this.laporanPerKategori = new LinkedHashMap<>();
    }

    public int getTotalBarang() { return totalBarang; }
    public int getBarangSelesai() { return barangSelesai; }
    public int getTotalFasilitas() { return totalFasilitas; }
    public int getFasilitasSelesai() { return fasilitasSelesai; }
    public int getKlaimPending() { return klaimPending; }
    public int getTotalPengguna() { return totalPengguna; }
    public int getTargetSelesai() { return targetSelesai; }
    public Map<String, Integer> getLaporanPerKategori() { return laporanPerKategori; }

    public void setTotalBarang(int totalBarang) { this.totalBarang = totalBarang; }
    public void setBarangSelesai(int barangSelesai) { this.barangSelesai = barangSelesai; }
    public void setTotalFasilitas(int totalFasilitas) { this.totalFasilitas = totalFasilitas; }
    public void setFasilitasSelesai(int fasilitasSelesai) { this.fasilitasSelesai = fasilitasSelesai; }
    public void setKlaimPending(int klaimPending) { this.klaimPending = klaimPending; }
    public void setTotalPengguna(int totalPengguna) { this.totalPengguna = totalPengguna; }
    public void setTargetSelesai(int targetSelesai) { this.targetSelesai = targetSelesai; }
    public void setLaporanPerKategori(Map<String, Integer> laporanPerKategori) {
        this.laporanPerKategori = laporanPerKategori;
    }

    public int getTotalLaporan() {
        return totalBarang + totalFasilitas;
    }

    public int getTotalSelesai() {
        return barangSelesai + fasilitasSelesai;
    }

    public int getDalamProses() {
        return Math.max(0, getTotalLaporan() - getTotalSelesai());
    }

    public double getPersentaseSelesai() {
        int total = getTotalLaporan();
        if (total == 0) {
            return 0.0;
        }
        double persen = (getTotalSelesai() * 100.0) / total;
        return Math.round(persen * 100.0) / 100.0;
    }
}
