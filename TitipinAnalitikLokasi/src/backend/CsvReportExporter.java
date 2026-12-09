package backend;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Map;

public class CsvReportExporter implements ReportExporter {
    @Override
    public void ekspor(File fileTujuan, StatistikRingkasan stat, ArrayList<Lokasi> daftarLokasi)
            throws AnalitikLokasiException {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileTujuan))) {
            out.println("RINGKASAN ANALITIK SISTEM TITIPIN");
            out.println("Metrik,Nilai");
            out.println("Total Laporan," + stat.getTotalLaporan());
            out.println("Laporan Selesai," + stat.getTotalSelesai());
            out.println("Dalam Proses," + stat.getDalamProses());
            out.println("Persentase Penyelesaian," + stat.getPersentaseSelesai() + "%");
            out.println("Target Layanan," + stat.getTargetSelesai() + "%");
            out.println("Klaim Menunggu Verifikasi," + stat.getKlaimPending());
            out.println("Total Pengguna Terdaftar," + stat.getTotalPengguna());
            out.println();

            out.println("LAPORAN PER KATEGORI");
            out.println("Kategori,Jumlah Laporan");
            for (Map.Entry<String, Integer> entry : stat.getLaporanPerKategori().entrySet()) {
                out.println(amanCsv(entry.getKey()) + "," + entry.getValue());
            }
            out.println();

            out.println("DAFTAR LOKASI & TITIK RAWAN TEMUAN");
            out.println("ID,Nama Lokasi,Gedung / Lantai,Total Pemakaian Laporan,Jumlah Barang Temuan");
            for (Lokasi lok : daftarLokasi) {
                out.println(
                        lok.getIdLokasi() + "," +
                        amanCsv(lok.getNamaLokasi()) + "," +
                        amanCsv(lok.getGedung()) + "," +
                        lok.getTotalPemakaian() + "," +
                        lok.getJumlahTemuan()
                );
            }
        } catch (IOException e) {
            throw new AnalitikLokasiException("Gagal menulis berkas CSV: " + e.getMessage());
        }
    }

    @Override
    public String getNamaFormat() {
        return "CSV";
    }

    @Override
    public String getEkstensi() {
        return "csv";
    }

    private String amanCsv(String nilai) {
        if (nilai == null) {
            return "";
        }
        String escaped = nilai.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
