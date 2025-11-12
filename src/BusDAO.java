import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusDAO {
    
    // Get all buses from database
    public List<String> getAllBuses() {
        List<String> buses = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM buses")) {
            
            while (rs.next()) {
                String busInfo = String.format(
                    "Bus ID: %d, Number: %s, Type: %s, Seats: %d",
                    rs.getInt("bus_id"),
                    rs.getString("bus_number"),
                    rs.getString("bus_type"),
                    rs.getInt("total_seats")
                );
                buses.add(busInfo);
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting buses: " + e.getMessage());
        }
        
        return buses;
    }
}