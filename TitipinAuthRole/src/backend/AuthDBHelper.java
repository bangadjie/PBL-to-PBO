package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AuthDBHelper {
    private static final String URL = "jdbc:postgresql://localhost:5432/titipin";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234"; // Sesuaikan dengan password PostgreSQL-mu

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}