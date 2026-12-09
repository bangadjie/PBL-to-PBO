package backend;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Map;

public class HtmlReportExporter implements ReportExporter {
    @Override
    public void ekspor(File fileTujuan, StatistikRingkasan stat, ArrayList<Lokasi> daftarLokasi)
            throws AnalitikLokasiException {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileTujuan))) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang=\"id\"><head><meta charset=\"UTF-8\">");
            out.println("<title>Laporan Analitik & Lokasi TITIPIN</title>");
            out.println("<style>body{font-family:Arial,sans-serif;margin:28px;color:#222}");
            out.println("table{border-collapse:collapse;width:100%;margin-bottom:22px}");
            out.println("th,td{border:1px solid #ccc;padding:8px 10px;text-align:left}");
            out.println("th{background:#f0f4f8}</style></head><body>");

            out.println("<h2>Laporan Analitik &amp; Master Lokasi TITIPIN</h2>");
            out.println("<table><tr><th>Metrik</th><th>Nilai</th></tr>");
            out.println("<tr><td>Total Laporan</td><td>" + stat.getTotalLaporan() + "</td></tr>");
            out.println("<tr><td>Laporan Selesai</td><td>" + stat.getTotalSelesai() + " (" + stat.getPersentaseSelesai() + "%)</td></tr>");
            out.println("<tr><td>Target Penyelesaian</td><td>" + stat.getTargetSelesai() + "%</td></tr>");
            out.println("<tr><td>Dalam Proses</td><td>" + stat.getDalamProses() + "</td></tr>");
            out.println("<tr><td>Klaim Pending</td><td>" + stat.getKlaimPending() + "</td></tr>");
            out.println("<tr><td>Total Pengguna</td><td>" + stat.getTotalPengguna() + "</td></tr></table>");

            out.println("<h3>Rekap Laporan per Kategori</h3><table><tr><th>Kategori</th><th>Jumlah</th></tr>");
            for (Map.Entry<String, Integer> entry : stat.getLaporanPerKategori().entrySet()) {
                out.println("<tr><td>" + escapeHtml(entry.getKey()) + "</td><td>" + entry.getValue() + "</td></tr>");
            }
            out.println("</table>");

            out.println("<h3>Master Lokasi &amp; Titik Rawan Barang Temuan</h3>");
            out.println("<table><tr><th>ID</th><th>Nama Lokasi</th><th>Gedung / Lantai</th><th>Dipakai Laporan</th><th>Barang Temuan</th></tr>");
            for (Lokasi lok : daftarLokasi) {
                out.println("<tr><td>" + lok.getIdLokasi() + "</td>" +
                        "<td>" + escapeHtml(lok.getNamaLokasi()) + "</td>" +
                        "<td>" + escapeHtml(lok.getGedung()) + "</td>" +
                        "<td>" + lok.getTotalPemakaian() + "</td>" +
                        "<td>" + lok.getJumlahTemuan() + "</td></tr>");
            }
            out.println("</table></body></html>");
        } catch (IOException e) {
            throw new AnalitikLokasiException("Gagal menulis berkas HTML: " + e.getMessage());
        }
    }

    @Override
    public String getNamaFormat() {
        return "HTML";
    }

    @Override
    public String getEkstensi() {
        return "html";
    }

    private String escapeHtml(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
