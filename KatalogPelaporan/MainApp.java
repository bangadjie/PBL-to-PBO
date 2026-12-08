package KatalogPelaporan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class MainApp {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/titipin";
        String user = "hafiz";
        String password = "mesebehcupwoi";

        DatabaseConnectionFactory connectionFactory = new DatabaseConnectionFactory(url, user, password);

        try (Connection connection = connectionFactory.getConnection()) {
            JdbcCatalogRepository repository = new JdbcCatalogRepository(connection);
            repository.ensureTableExists();

            CatalogService catalogService = new CatalogService(repository);
            ReportingService reportingService = new ReportingService(catalogService);

            catalogService.addCatalogItem(new LostItem(
                    "BRG-01", "Tumbler Hitam", "Gedung Sipil Lt. 2",
                    LocalDate.of(2026, 11, 10), "OPEN", "Pos Satpam JTI", "RDM-8821"
            ));
            catalogService.addCatalogItem(new FacilityItem(
                    "FSL-04", "AC Tidak Dingin", "Lab Komputasi 2",
                    LocalDate.of(2026, 11, 12), "IN_PROGRESS", "Gedung TI Lt. 3", "Sedang"
            ));

            System.out.println(reportingService.generateReport(
                    "Laporan Katalog & Pelaporan TITIPIN",
                    new KeywordCatalogFilter("TI"),
                    new TextReportExporter()
            ));

            System.out.println(reportingService.generateReport(
                    "Rekap Status OPEN",
                    new StatusCatalogFilter("OPEN"),
                    new CsvReportExporter()
            ));
        } catch (SQLException e) {
            throw new IllegalStateException("Koneksi database gagal", e);
        }
    }
}
