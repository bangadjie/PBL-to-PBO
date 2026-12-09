package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AnalitikDBHelper {
    private static final String URL = "jdbc:postgresql://localhost:5432/titipinnnn";
    private static final String USER = "postgres";
    private static final String PASSWORD = "RisolMayo26";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
