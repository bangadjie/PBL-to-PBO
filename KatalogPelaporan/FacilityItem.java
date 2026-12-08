package KatalogPelaporan;

import java.time.LocalDate;

public class FacilityItem extends CatalogItem {
    private final String buildingRoom;
    private final String severity;

    public FacilityItem(String id, String title, String location, LocalDate reportedDate,
                        String status, String buildingRoom, String severity) {
        super(id, title, location, reportedDate, status);
        this.buildingRoom = buildingRoom;
        this.severity = severity;
    }

    public String getBuildingRoom() {
        return buildingRoom;
    }

    public String getSeverity() {
        return severity;
    }

    @Override
    public String getTypeLabel() {
        return "FASILITAS";
    }

    @Override
    public String getExtraInfo() {
        return "Ruang: " + buildingRoom + " | Tingkat: " + severity;
    }
}