package backend;

import java.util.ArrayList;

public abstract class LokasiKriteria {
    protected String keyword;

    public LokasiKriteria(String keyword) {
        this.keyword = (keyword == null) ? "" : keyword.trim().toLowerCase();
    }

    protected ArrayList<Lokasi> filterKataKunci(ArrayList<Lokasi> sumber) {
        ArrayList<Lokasi> hasil = new ArrayList<>();
        for (Lokasi lok : sumber) {
            if (keyword.isEmpty()) {
                hasil.add(lok);
            } else {
                String nama = lok.getNamaLokasi() == null ? "" : lok.getNamaLokasi().toLowerCase();
                String gedung = lok.getGedung() == null ? "" : lok.getGedung().toLowerCase();
                if (nama.contains(keyword) || gedung.contains(keyword)) {
                    hasil.add(lok);
                }
            }
        }
        return hasil;
    }

    public abstract ArrayList<Lokasi> terapkan(ArrayList<Lokasi> sumber);

    public abstract String getLabelMode();
}
