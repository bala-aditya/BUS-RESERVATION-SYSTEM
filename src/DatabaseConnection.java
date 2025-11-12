import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Your database information - change these to match your Oracle setup
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USERNAME = "system";  // Change this!
    private static final String PASSWORD = "abc123";  // Change this!
    
    public static Connection getConnection() {
        try {
            // Load the Oracle driver
            Class.forName("oracle.jdbc.driver.OracleDriver");
            
            // Create connection
            Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("Connected to database successfully!");
            return connection;
            
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }
}