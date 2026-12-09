package backend;

import java.io.File;
import java.util.ArrayList;

public interface ReportExporter {
    void ekspor(File fileTujuan, StatistikRingkasan stat, ArrayList<Lokasi> daftarLokasi)
            throws AnalitikLokasiException;

    String getNamaFormat();

    String getEkstensi();
}
