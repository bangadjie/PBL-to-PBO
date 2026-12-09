package backend;

public class Lokasi {
    private int idLokasi;
    private String namaLokasi;
    private String gedung;
    private boolean aktif;
    private int totalPemakaian;
    private int jumlahTemuan;

    public Lokasi(int idLokasi, String namaLokasi, String gedung, boolean aktif) {
        this.idLokasi = idLokasi;
        this.namaLokasi = namaLokasi;
        this.gedung = gedung;
        this.aktif = aktif;
    }

    public int getIdLokasi() { return idLokasi; }
    public String getNamaLokasi() { return namaLokasi; }
    public String getGedung() { return gedung; }
    public boolean isAktif() { return aktif; }
    public int getTotalPemakaian() { return totalPemakaian; }
    public int getJumlahTemuan() { return jumlahTemuan; }

    public void setIdLokasi(int idLokasi) { this.idLokasi = idLokasi; }
    public void setNamaLokasi(String namaLokasi) { this.namaLokasi = namaLokasi; }
    public void setGedung(String gedung) { this.gedung = gedung; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public void setTotalPemakaian(int totalPemakaian) { this.totalPemakaian = totalPemakaian; }
    public void setJumlahTemuan(int jumlahTemuan) { this.jumlahTemuan = jumlahTemuan; }

    public boolean bisaDinonaktifkan() {
        return this.totalPemakaian == 0;
    }
}
