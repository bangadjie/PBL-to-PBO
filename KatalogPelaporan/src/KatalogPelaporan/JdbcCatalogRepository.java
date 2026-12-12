package KatalogPelaporan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcCatalogRepository implements CatalogRepository {

    private final Connection connection;

    public JdbcCatalogRepository(Connection connection) {
        this.connection = connection;
    }

    public void ensureTableExists() {
        String sql = "CREATE TABLE IF NOT EXISTS catalog_items ("
                + "id VARCHAR(20) PRIMARY KEY, "
                + "item_type VARCHAR(20) NOT NULL, "
                + "title VARCHAR(150) NOT NULL, "
                + "location VARCHAR(150) NOT NULL, "
                + "reported_date DATE NOT NULL, "
                + "status VARCHAR(30) NOT NULL, "
                + "storage_post VARCHAR(100), "
                + "redeem_code VARCHAR(50), "
                + "room_or_building VARCHAR(120), "
                + "damage_level VARCHAR(50)"
                + ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyiapkan tabel catalog_items", e);
        }
    }

    @Override
    public List<CatalogItem> findAll() {
        List<CatalogItem> result = new ArrayList<>();
        String sql = "SELECT id, item_type, title, location, reported_date, status, "
                + "storage_post, redeem_code, room_or_building, damage_level "
                + "FROM catalog_items ORDER BY reported_date DESC, id ASC";

        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String type = rs.getString("item_type");
                String id = rs.getString("id");
                String title = rs.getString("title");
                String location = rs.getString("location");
                Date dbDate = rs.getDate("reported_date");
                LocalDate date = (dbDate != null) ? dbDate.toLocalDate() : LocalDate.now();
                String status = rs.getString("status");

                if ("FACILITY".equalsIgnoreCase(type)) {
                    result.add(new FacilityItem(
                            id, title, location, date, status,
                            rs.getString("room_or_building"),
                            rs.getString("damage_level")
                    ));
                } else {
                    result.add(new LostItem(
                            id, title, location, date, status,
                            rs.getString("storage_post"),
                            rs.getString("redeem_code")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil data katalog dari database", e);
        }
        return result;
    }

    @Override
    public void save(CatalogItem item) {
        String sql = "INSERT INTO catalog_items ("
                + "id, item_type, title, location, reported_date, status, "
                + "storage_post, redeem_code, room_or_building, damage_level"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, item instanceof FacilityItem ? "FACILITY" : "LOST");
            ps.setString(3, item.getTitle());
            ps.setString(4, item.getLocation());
            ps.setDate(5, Date.valueOf(item.getReportedDate()));
            ps.setString(6, item.getStatus());

            if (item instanceof LostItem lost) {
                ps.setString(7, lost.getStoragePost());
                ps.setString(8, lost.getRedeemCode());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            } else if (item instanceof FacilityItem facility) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, facility.getBuildingRoom());
                ps.setString(10, facility.getSeverity());
            } else {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan data katalog ke database: " + item.getId(), e);
        }
    }

    @Override
    public void updateStatus(String id, String status) {
        String sql = "UPDATE catalog_items SET status = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui status item di database: " + id, e);
        }
    }
}
