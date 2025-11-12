import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RouteDAO {
    
    // Search for routes between two cities
    public List<String> searchRoutes(String fromCity, String toCity) {
        List<String> routes = new ArrayList<>();
        String sql = "SELECT r.route_id, b.bus_number, r.source, r.destination, " +
                    "r.departure_date, r.fare, r.available_seats " +
                    "FROM routes r JOIN buses b ON r.bus_id = b.bus_id " +
                    "WHERE UPPER(r.source) LIKE ? AND UPPER(r.destination) LIKE ? " +
                    "AND r.available_seats > 0";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + fromCity.toUpperCase() + "%");
            pstmt.setString(2, "%" + toCity.toUpperCase() + "%");
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String routeInfo = String.format(
                    "Route ID: %d | Bus: %s | %s to %s | Date: %s | Fare: $%.2f | Seats: %d",
                    rs.getInt("route_id"),
                    rs.getString("bus_number"),
                    rs.getString("source"),
                    rs.getString("destination"),
                    rs.getDate("departure_date"),
                    rs.getDouble("fare"),
                    rs.getInt("available_seats")
                );
                routes.add(routeInfo);
            }
            
        } catch (SQLException e) {
            System.out.println("Error searching routes: " + e.getMessage());
        }
        
        return routes;
    }
}