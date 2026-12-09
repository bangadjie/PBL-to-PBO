package backend;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class LokasiUrutLantai extends LokasiKriteria {
    public LokasiUrutLantai(String keyword) {
        super(keyword);
    }

    @Override
    public ArrayList<Lokasi> terapkan(ArrayList<Lokasi> sumber) {
        ArrayList<Lokasi> hasil = filterKataKunci(sumber);
        Collections.sort(hasil, new Comparator<Lokasi>() {
            @Override
            public int compare(Lokasi a, Lokasi b) {
                String gA = a.getGedung() == null ? "" : a.getGedung();
                String gB = b.getGedung() == null ? "" : b.getGedung();
                int cmpGedung = gA.compareToIgnoreCase(gB);
                if (cmpGedung != 0) {
                    return cmpGedung;
                }
                String nA = a.getNamaLokasi() == null ? "" : a.getNamaLokasi();
                String nB = b.getNamaLokasi() == null ? "" : b.getNamaLokasi();
                return nA.compareToIgnoreCase(nB);
            }
        });
        return hasil;
    }

    @Override
    public String getLabelMode() {
        return "Urut Lantai / Gedung";
    }
}
