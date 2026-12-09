package backend;

public class Pengaturan {
    private String namaAplikasi;
    private int retensiHari;
    private int targetSelesai;
    private String notifikasiEmail;

    public Pengaturan(String namaAplikasi, int retensiHari, int targetSelesai, String notifikasiEmail) {
        this.namaAplikasi = namaAplikasi;
        this.retensiHari = retensiHari;
        this.targetSelesai = targetSelesai;
        this.notifikasiEmail = notifikasiEmail;
    }

    public String getNamaAplikasi() { return namaAplikasi; }
    public int getRetensiHari() { return retensiHari; }
    public int getTargetSelesai() { return targetSelesai; }
    public String getNotifikasiEmail() { return notifikasiEmail; }

    public void setNamaAplikasi(String namaAplikasi) { this.namaAplikasi = namaAplikasi; }
    public void setRetensiHari(int retensiHari) { this.retensiHari = retensiHari; }
    public void setTargetSelesai(int targetSelesai) { this.targetSelesai = targetSelesai; }
    public void setNotifikasiEmail(String notifikasiEmail) { this.notifikasiEmail = notifikasiEmail; }
}
