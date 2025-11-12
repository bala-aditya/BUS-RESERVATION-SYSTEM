import java.util.List;
import java.util.Scanner;

public class BusReservationTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BusDAO busDAO = new BusDAO();
        RouteDAO routeDAO = new RouteDAO();
        BookingDAO bookingDAO = new BookingDAO();
        
        while (true) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("           BUS RESERVATION SYSTEM");
            System.out.println("-".repeat(50));
            System.out.println("1.  View All Buses");
            System.out.println("2.  Search Routes");
            System.out.println("3.  Book Ticket");
            System.out.println("4.  Show My Ticket");
            System.out.println("5. My Booking History");
            System.out.println("6.  Cancel Booking");
            System.out.println("7. Exit");
            System.out.print("Choose an option (1-7): ");
            
            // Handle invalid input (non-numbers)
            if (!scanner.hasNextInt()) {
                System.out.println("❌ Please enter a valid number (1-7)!");
                scanner.nextLine(); // clear invalid input
                continue;
            }
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            switch (choice) {
                case 1:
                    viewAllBuses(busDAO);
                    break;
                    
                case 2:
                    searchRoutes(routeDAO, scanner);
                    break;
                    
                case 3:
                    bookTicket(bookingDAO, scanner);
                    break;
                    
                case 4:
                    showTicket(bookingDAO, scanner);
                    break;
                    
                case 5:
                    showPassengerTickets(bookingDAO, scanner);
                    break;
                    
                case 6:
                    cancelBooking(bookingDAO, scanner);
                    break;
                    
                case 7:
                    System.out.println("\nThank you for using Bus Reservation System! 👋");
                    System.out.println("Have a safe journey! 🚌✨");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("❌ Invalid choice! Please enter a number between 1-7.");
            }
        }
    }
    
    private static void viewAllBuses(BusDAO busDAO) {
        System.out.println("\n--- 🚌 ALL BUSES ---");
        List<String> buses = busDAO.getAllBuses();
        if (buses.isEmpty()) {
            System.out.println("No buses found in the system.");
        } else {
            for (String bus : buses) {
                System.out.println("✅ " + bus);
            }
        }
        System.out.println("-------------------");
    }
    
    private static void searchRoutes(RouteDAO routeDAO, Scanner scanner) {
        System.out.println("\n--- 🔍 SEARCH ROUTES ---");
        System.out.print("Enter departure city: ");
        String source = scanner.nextLine();
        System.out.print("Enter destination city: ");
        String destination = scanner.nextLine();
        
        if (source.trim().isEmpty() || destination.trim().isEmpty()) {
            System.out.println("❌ Please enter both source and destination cities!");
            return;
        }
        
        List<String> routes = routeDAO.searchRoutes(source, destination);
        System.out.println("\n--- 🗺️ AVAILABLE ROUTES ---");
        if (routes.isEmpty()) {
            System.out.println("😞 No available routes found between " + source + " and " + destination);
            System.out.println("Please check the city names or try different cities.");
        } else {
            System.out.println("Found " + routes.size() + " route(s):");
            for (int i = 0; i < routes.size(); i++) {
                System.out.println((i + 1) + ". 🎯 " + routes.get(i));
            }
        }
        System.out.println("------------------------");
    }
    
    private static void bookTicket(BookingDAO bookingDAO, Scanner scanner) {
        System.out.println("\n--- 💺 BOOK TICKET ---");
        
        System.out.print("Enter Route ID: ");
        if (!scanner.hasNextInt()) {
            System.out.println("❌ Please enter a valid Route ID (number)!");
            scanner.nextLine(); // clear invalid input
            return;
        }
        int routeId = scanner.nextInt();
        
        System.out.print("Enter Passenger ID: ");
        if (!scanner.hasNextInt()) {
            System.out.println("❌ Please enter a valid Passenger ID (number)!");
            scanner.nextLine(); // clear invalid input
            return;
        }
        int passengerId = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        System.out.print("Enter Seat Number (e.g., A1, B3): ");
        String seatNumber = scanner.nextLine().toUpperCase().trim();
        
        if (seatNumber.isEmpty()) {
            System.out.println("❌ Please enter a seat number!");
            return;
        }
        
        boolean success = bookingDAO.bookTicket(routeId, passengerId, seatNumber);
        if (success) {
            System.out.println("✨ Ticket booked successfully!");
            System.out.println("💡 Use 'Show My Ticket' option to view your ticket details.");
        } else {
            System.out.println("❌ Failed to book ticket. Please check the details and try again.");
        }
        System.out.println("---------------------");
    }
    
    private static void showTicket(BookingDAO bookingDAO, Scanner scanner) {
        System.out.println("\n--- 🎫 SHOW MY TICKET ---");
        System.out.print("Enter Booking ID: ");
        
        // Check if input is a valid number
        if (!scanner.hasNextInt()) {
            System.out.println("❌ Please enter a valid Booking ID (number)!");
            scanner.nextLine(); // clear invalid input
            return;
        }
        
        int bookingId = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        if (bookingId <= 0) {
            System.out.println("❌ Booking ID must be a positive number!");
            return;
        }
        
        System.out.println("🔍 Searching for your ticket...");
        bookingDAO.showTicket(bookingId);
        System.out.println("------------------------");
    }
    
    private static void showPassengerTickets(BookingDAO bookingDAO, Scanner scanner) {
        System.out.println("\n--- 📋 MY BOOKING HISTORY ---");
        System.out.print("Enter your Passenger ID: ");
        
        // Check if input is a valid number
        if (!scanner.hasNextInt()) {
            System.out.println("❌ Please enter a valid Passenger ID (number)!");
            scanner.nextLine(); // clear invalid input
            return;
        }
        
        int passengerId = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        if (passengerId <= 0) {
            System.out.println("❌ Passenger ID must be a positive number!");
            return;
        }
        
        System.out.println("🔍 Fetching your booking history...");
        bookingDAO.showPassengerTickets(passengerId);
        System.out.println("-----------------------------");
    }
    
    private static void cancelBooking(BookingDAO bookingDAO, Scanner scanner) {
        System.out.println("\n--- ❌ CANCEL BOOKING ---");
        System.out.print("Enter Booking ID to cancel: ");
        
        // Check if input is a valid number
        if (!scanner.hasNextInt()) {
            System.out.println("❌ Please enter a valid Booking ID (number)!");
            scanner.nextLine(); // clear invalid input
            return;
        }
        
        int bookingId = scanner.nextInt();
        scanner.nextLine(); // consume newline
        
        if (bookingId <= 0) {
            System.out.println("❌ Booking ID must be a positive number!");
            return;
        }
        
        System.out.print("Are you sure you want to cancel booking " + bookingId + "? (yes/no): ");
        String confirmation = scanner.nextLine();
        
        if (confirmation.equalsIgnoreCase("yes") || confirmation.equalsIgnoreCase("y")) {
            System.out.println("⏳ Processing cancellation...");
            boolean success = bookingDAO.cancelBooking(bookingId);
            if (success) {
                System.out.println("✅ Booking cancelled successfully!");
                System.out.println("💰 Refund will be processed within 3-5 business days.");
            } else {
                System.out.println("❌ Failed to cancel booking. Possible reasons:");
                System.out.println("   • Booking ID not found");
                System.out.println("   • Booking already cancelled");
                System.out.println("   • Invalid Booking ID");
            }
        } else {
            System.out.println("ℹ️  Cancellation aborted. Your booking remains confirmed.");
        }
        System.out.println("--------------------------");
    }
}