package KatalogPelaporan;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ReportRecord {
    private final String reportTitle;
    private final LocalDate generatedDate;
    private final List<CatalogItem> items;

    public ReportRecord(String reportTitle, LocalDate generatedDate, List<CatalogItem> items) {
        this.reportTitle = Objects.requireNonNull(reportTitle, "Judul laporan wajib diisi");
        this.generatedDate = Objects.requireNonNull(generatedDate, "Tanggal laporan wajib diisi");
        this.items = List.copyOf(Objects.requireNonNull(items, "Daftar item tidak boleh null"));
    }

    public String getReportTitle() {
        return reportTitle;
    }

    public LocalDate getGeneratedDate() {
        return generatedDate;
    }

    public List<CatalogItem> getItems() {
        return items;
    }
}
