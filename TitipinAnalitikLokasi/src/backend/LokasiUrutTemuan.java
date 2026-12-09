package backend;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class LokasiUrutTemuan extends LokasiKriteria {
    public LokasiUrutTemuan(String keyword) {
        super(keyword);
    }

    @Override
    public ArrayList<Lokasi> terapkan(ArrayList<Lokasi> sumber) {
        ArrayList<Lokasi> hasil = filterKataKunci(sumber);
        Collections.sort(hasil, new Comparator<Lokasi>() {
            @Override
            public int compare(Lokasi a, Lokasi b) {
                int selisih = Integer.compare(b.getJumlahTemuan(), a.getJumlahTemuan());
                if (selisih != 0) {
                    return selisih;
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
        return "Titik Rawan (Barang Temuan Terbanyak)";
    }
}
