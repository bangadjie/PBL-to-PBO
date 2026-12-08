package KatalogPelaporan;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ReportingService {
    private final CatalogService catalogService;

    public ReportingService(CatalogService catalogService) {
        this.catalogService = Objects.requireNonNull(catalogService, "CatalogService wajib diisi");
    }

    public String generateReport(String reportTitle, CatalogFilter filter, ReportExporter exporter) {
        Objects.requireNonNull(exporter, "ReportExporter wajib diisi");
        List<CatalogItem> items = catalogService.getCatalog(filter);
        ReportRecord record = new ReportRecord(reportTitle, LocalDate.now(), items);
        return exporter.export(record);
    }
}
