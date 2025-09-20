import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {
    private static DatabaseConnector dc;  // Singleton instance

    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Wamiq@123";

    // Private constructor to prevent instantiation
    private DatabaseConnector() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Load driver once
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC driver not found.");
        }
    }

    // Method to return singleton instance
    public static DatabaseConnector getInstance() {
        if (dc == null) {
            dc = new DatabaseConnector();
        }
        return dc;
    }

    // Method to get database connection
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
