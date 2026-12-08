package KatalogPelaporan;

public class TextReportExporter implements ReportExporter {
    @Override
    public String export(ReportRecord report) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(report.getReportTitle()).append(" ===\n");
        sb.append("Tanggal Cetak: ").append(report.getGeneratedDate()).append("\n");
        sb.append("Total Item: ").append(report.getItems().size()).append("\n\n");

        int no = 1;
        for (CatalogItem item : report.getItems()) {
            sb.append(no++).append(". ").append(item.formatCatalogLine()).append("\n");
        }
        return sb.toString();
    }
}
