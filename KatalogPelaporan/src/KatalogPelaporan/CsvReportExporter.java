package KatalogPelaporan;

public class CsvReportExporter implements ReportExporter {
    @Override
    public String export(ReportRecord report) {
        StringBuilder sb = new StringBuilder();
        sb.append("id,jenis,judul,lokasi,tanggal_lapor,status,info_tambahan\n");

        for (CatalogItem item : report.getItems()) {
            sb.append(escapeCsv(item.getId())).append(",")
              .append(escapeCsv(item.getTypeLabel())).append(",")
              .append(escapeCsv(item.getTitle())).append(",")
              .append(escapeCsv(item.getLocation())).append(",")
              .append(escapeCsv(item.getReportedDate().toString())).append(",")
              .append(escapeCsv(item.getStatus())).append(",")
              .append(escapeCsv(item.getExtraInfo())).append("\n");
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
