import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    
    // Book a ticket with total amount calculation
    public boolean bookTicket(int routeId, int passengerId, String seatNumber) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("❌ Database connection failed!");
                return false;
            }
            conn.setAutoCommit(false);
            
            // First, get the fare for this route
            double fare = 0;
            String fareSQL = "SELECT fare, available_seats FROM routes WHERE route_id = ?";
            try (PreparedStatement fareStmt = conn.prepareStatement(fareSQL)) {
                fareStmt.setInt(1, routeId);
                ResultSet rs = fareStmt.executeQuery();
                if (rs.next()) {
                    fare = rs.getDouble("fare");
                    int availableSeats = rs.getInt("available_seats");
                    if (availableSeats <= 0) {
                        System.out.println("❌ No seats available on this route!");
                        return false;
                    }
                } else {
                    System.out.println("❌ Route ID " + routeId + " not found!");
                    return false;
                }
            }
            
            // Check if passenger exists
            String checkPassengerSQL = "SELECT name FROM passengers WHERE passenger_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkPassengerSQL)) {
                checkStmt.setInt(1, passengerId);
                ResultSet rs = checkStmt.executeQuery();
                if (!rs.next()) {
                    System.out.println("❌ Passenger ID " + passengerId + " not found!");
                    System.out.println("💡 Please register as a passenger first.");
                    return false;
                }
            }
            
            // Check if seat is already booked
            String checkSeatSQL = "SELECT * FROM bookings WHERE route_id = ? AND seat_number = ? AND status = 'CONFIRMED'";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSeatSQL)) {
                checkStmt.setInt(1, routeId);
                checkStmt.setString(2, seatNumber);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    System.out.println("❌ Seat " + seatNumber + " is already booked! Please choose another seat.");
                    return false;
                }
            }
            
            // Insert booking with total amount
            String insertSQL = "INSERT INTO bookings (booking_id, route_id, passenger_id, seat_number, total_amount) " +
                             "VALUES (booking_seq.NEXTVAL, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL, new String[]{"booking_id"})) {
                pstmt.setInt(1, routeId);
                pstmt.setInt(2, passengerId);
                pstmt.setString(3, seatNumber);
                pstmt.setDouble(4, fare);
                
                int rowsInserted = pstmt.executeUpdate();
                
                if (rowsInserted > 0) {
                    // Update available seats
                    String updateSQL = "UPDATE routes SET available_seats = available_seats - 1 WHERE route_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
                        updateStmt.setInt(1, routeId);
                        updateStmt.executeUpdate();
                    }
                    
                    conn.commit();
                    
                    // Get the generated booking ID
                    ResultSet rs = pstmt.getGeneratedKeys();
                    if (rs.next()) {
                        int bookingId = rs.getInt(1);
                        System.out.println("✨ Ticket booked successfully! Your Booking ID: " + bookingId);
                        System.out.println("💰 Total Amount: $" + fare);
                    }
                    return true;
                }
            }
            
            conn.rollback();
            return false;
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Error during rollback: " + ex.getMessage());
            }
            
            // Check for specific SQL errors
            if (e.getMessage().contains("ORA-00001")) {
                System.out.println("❌ This seat is already booked! Please choose another seat.");
            } else if (e.getMessage().contains("ORA-02291")) {
                System.out.println("❌ Invalid Route ID or Passenger ID! Please check your details.");
            } else {
                System.out.println("❌ Error booking ticket: " + e.getMessage());
            }
            return false;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    // Get booking details by booking ID
    public void showTicket(int bookingId) {
        String sql = "SELECT b.booking_id, b.booking_date, b.seat_number, b.status, " +
                    "b.total_amount, p.name as passenger_name, p.email, p.phone, " +
                    "r.source, r.destination, r.departure_date, r.fare, " +
                    "bus.bus_number, bus.bus_type " +
                    "FROM bookings b " +
                    "JOIN passengers p ON b.passenger_id = p.passenger_id " +
                    "JOIN routes r ON b.route_id = r.route_id " +
                    "JOIN buses bus ON r.bus_id = bus.bus_id " +
                    "WHERE b.booking_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.out.println("❌ Database connection failed!");
                return;
            }
            
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Display ticket in a nice format
                System.out.println("\n" + "═".repeat(50));
                System.out.println("           🎫 BUS TICKET");
                System.out.println("═".repeat(50));
                System.out.println("📋 Booking ID: " + rs.getInt("booking_id"));
                System.out.println("👤 Passenger: " + rs.getString("passenger_name"));
                System.out.println("📧 Email: " + rs.getString("email"));
                System.out.println("📞 Phone: " + rs.getString("phone"));
                System.out.println("─".repeat(50));
                System.out.println("🚌 Bus: " + rs.getString("bus_number") + " (" + rs.getString("bus_type") + ")");
                System.out.println("📍 Route: " + rs.getString("source") + " → " + rs.getString("destination"));
                System.out.println("📅 Departure: " + rs.getDate("departure_date"));
                System.out.println("💺 Seat: " + rs.getString("seat_number"));
                System.out.println("💰 Fare: $" + rs.getDouble("fare"));
                System.out.println("─".repeat(50));
                System.out.println("📅 Booking Date: " + rs.getTimestamp("booking_date"));
                System.out.println("📊 Status: " + getStatusEmoji(rs.getString("status")) + " " + rs.getString("status"));
                System.out.println("═".repeat(50));
            } else {
                System.out.println("❌ Ticket not found with Booking ID: " + bookingId);
                System.out.println("💡 Possible reasons:");
                System.out.println("   • You entered wrong Booking ID");
                System.out.println("   • You haven't booked any ticket yet");
                System.out.println("   • The booking was cancelled");
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error fetching ticket: " + e.getMessage());
        }
    }
    
    // Show all tickets for a passenger
    public void showPassengerTickets(int passengerId) {
        String sql = "SELECT b.booking_id, b.booking_date, b.seat_number, b.status, " +
                    "b.total_amount, r.source, r.destination, r.departure_date, " +
                    "bus.bus_number, bus.bus_type " +
                    "FROM bookings b " +
                    "JOIN routes r ON b.route_id = r.route_id " +
                    "JOIN buses bus ON r.bus_id = bus.bus_id " +
                    "WHERE b.passenger_id = ? " +
                    "ORDER BY b.booking_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.out.println("❌ Database connection failed!");
                return;
            }
            
            pstmt.setInt(1, passengerId);
            ResultSet rs = pstmt.executeQuery();
            
            boolean hasTickets = false;
            int ticketCount = 0;
            
            while (rs.next()) {
                if (!hasTickets) {
                    System.out.println("\n" + "📋".repeat(50));
                    System.out.println("           YOUR BOOKING HISTORY");
                    System.out.println("📋".repeat(50));
                    hasTickets = true;
                }
                
                ticketCount++;
                System.out.println("🎫 Booking ID: " + rs.getInt("booking_id"));
                System.out.println("🚌 Bus: " + rs.getString("bus_number") + " (" + rs.getString("bus_type") + ")");
                System.out.println("📍 Route: " + rs.getString("source") + " → " + rs.getString("destination"));
                System.out.println("📅 Journey Date: " + rs.getDate("departure_date"));
                System.out.println("💺 Seat: " + rs.getString("seat_number"));
                System.out.println("💰 Amount: $" + rs.getDouble("total_amount"));
                System.out.println("📊 Status: " + getStatusEmoji(rs.getString("status")) + " " + rs.getString("status"));
                System.out.println("🕒 Booked on: " + rs.getTimestamp("booking_date"));
                
                if (rs.next()) {
                    System.out.println("─".repeat(40));
                    // Move cursor back because we used rs.next() to check
                    rs.previous();
                } else {
                    System.out.println("\n📊 Total Bookings: " + ticketCount);
                }
            }
            
            if (!hasTickets) {
                System.out.println("❌ No tickets found for Passenger ID: " + passengerId);
                System.out.println("💡 Possible reasons:");
                System.out.println("   • You haven't booked any tickets yet");
                System.out.println("   • You entered wrong Passenger ID");
                System.out.println("   • All your bookings were cancelled");
                System.out.println("   • Please book a ticket first using option 3");
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Error fetching booking history: " + e.getMessage());
        }
    }
    
    // Cancel a booking
    public boolean cancelBooking(int bookingId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("❌ Database connection failed!");
                return false;
            }
            conn.setAutoCommit(false);
            
            // 1. Get route ID from booking
            String getRouteSQL = "SELECT route_id, status FROM bookings WHERE booking_id = ?";
            PreparedStatement getStmt = conn.prepareStatement(getRouteSQL);
            getStmt.setInt(1, bookingId);
            ResultSet rs = getStmt.executeQuery();
            
            if (rs.next()) {
                String status = rs.getString("status");
                if ("CANCELLED".equals(status)) {
                    System.out.println("❌ This booking is already cancelled!");
                    return false;
                }
                
                int routeId = rs.getInt("route_id");
                
                // 2. Update booking status
                String updateBookingSQL = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateBookingSQL);
                updateStmt.setInt(1, bookingId);
                updateStmt.executeUpdate();
                
                // 3. Increase available seats
                String updateSeatsSQL = "UPDATE routes SET available_seats = available_seats + 1 WHERE route_id = ?";
                PreparedStatement seatsStmt = conn.prepareStatement(updateSeatsSQL);
                seatsStmt.setInt(1, routeId);
                seatsStmt.executeUpdate();
                
                conn.commit();
                return true;
            } else {
                System.out.println("❌ Booking ID " + bookingId + " not found!");
                return false;
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Error during rollback: " + ex.getMessage());
            }
            System.out.println("❌ Error cancelling booking: " + e.getMessage());
            return false;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error resetting auto-commit: " + e.getMessage());
            }
        }
    }
    
    // Helper method to get emoji for status
    private String getStatusEmoji(String status) {
        switch (status.toUpperCase()) {
            case "CONFIRMED": return "✅";
            case "CANCELLED": return "❌";
            case "PENDING": return "⏳";
            default: return "❓";
        }
    }
}