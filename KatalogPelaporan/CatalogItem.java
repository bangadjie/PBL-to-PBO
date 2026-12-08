package KatalogPelaporan;

import java.time.LocalDate;
import java.util.Objects;

public abstract class CatalogItem {
    private final String id;
    private final String title;
    private final String location;
    private final LocalDate reportedDate;
    private String status;

    protected CatalogItem(String id, String title, String location, LocalDate reportedDate, String status) {
        this.id = Objects.requireNonNull(id, "ID tidak boleh kosong");
        this.title = Objects.requireNonNull(title, "Judul tidak boleh kosong");
        this.location = Objects.requireNonNull(location, "Lokasi tidak boleh kosong");
        this.reportedDate = Objects.requireNonNull(reportedDate, "Tanggal tidak boleh kosong");
        this.status = (status == null || status.isBlank()) ? "OPEN" : status.trim();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public String getStatus() {
        return status;
    }

    public void updateStatus(String newStatus) {
        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Status tidak boleh kosong");
        }
        this.status = newStatus.trim();
    }

    public abstract String getTypeLabel();

    public abstract String getExtraInfo();

    public String formatCatalogLine() {
        return String.format("[%s] #%s - %s (%s) | Status: %s | %s",
                getTypeLabel(), id, title, location, status, getExtraInfo());
    }
}
