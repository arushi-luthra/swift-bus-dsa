import datastructures.RouteSearchTree;
import models.*;
import java.io.*;
import java.util.*;

public class Main {
    private static final String ROUTES_FILE = "routes.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";
    private static final String USERS_FILE = "users.txt";
    private static Route[] routes = new Route[100];
    private static RouteSearchTree routeSearchTree = new RouteSearchTree();
    private static Scanner sc = new Scanner(System.in);
    private static List<User> users = new ArrayList<>();
    private static User currentUser = null;

    public static void main(String[] args) {
        try {
            loadRoutesFromFile();
            loadBookingsFromFile();
            users = User.loadUsersFromFile(USERS_FILE);
        } catch (IOException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }

        int choice;
        do {
            System.out.println("\n=== Bus Reservation System ===");
            System.out.println("1. Admin Login");
            System.out.println("2. User Login");
            System.out.println("3. User Register");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            choice = getIntInput();

            switch (choice) {
                case 1 -> adminLogin();
                case 2 -> userLogin();
                case 3 -> userRegister();
                case 4 -> System.out.println("Exiting... Goodbye!");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 4);

        try {
            saveRoutesToFile();
            saveBookingsToFile();
            User.saveUsersToFile(users, USERS_FILE);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a valid number: ");
            }
        }
    }

    private static void userRegister() {
        System.out.println("\n--- User Registration ---");
        System.out.print("Enter username: ");
        String username = sc.nextLine();

        // Check if username already exists
        boolean userExists = users.stream().anyMatch(u -> u.username.equals(username));
        if (userExists) {
            System.out.println("Username already exists. Please try another.");
            return;
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        // Create and add new user
        User newUser = new User(username, password, false);
        users.add(newUser);
        System.out.println("Registration successful! You can now login.");

        try {
            User.saveUsersToFile(users, USERS_FILE);
        } catch (IOException e) {
            System.out.println("Error saving user data: " + e.getMessage());
        }
    }

    private static void userLogin() {
        System.out.println("\n--- User Login ---");
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        // Find user
        Optional<User> userOpt = users.stream()
                .filter(u -> u.username.equals(username) && u.password.equals(password) && !u.isAdmin)
                .findFirst();

        if (userOpt.isPresent()) {
            currentUser = userOpt.get();
            System.out.println("Login successful! Welcome, " + currentUser.username + "!");
            userPanel();
        } else {
            System.out.println("Invalid credentials or user doesn't exist.");
            System.out.print("Would you like to register? (y/n): ");
            String choice = sc.nextLine();
            if (choice.equalsIgnoreCase("y")) {
                userRegister();
            }
        }
    }

    private static void userPanel() {
        int choice;
        do {
            System.out.println("\n--- User Panel ---");
            System.out.println("1. Book Seat");
            System.out.println("2. Cancel Booking");
            System.out.println("3. View Seat Layout");
            System.out.println("4. Change Seat");
            System.out.println("5. Update Username");
            System.out.println("6. Search Route by ID");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");
            choice = getIntInput();

            switch (choice) {
                case 1 -> bookSeat();
                case 2 -> cancelBooking();
                case 3 -> viewSeatLayout();
                case 4 -> changeSeat();
                case 5 -> updateUsername();
                case 6 -> searchRouteById();
                case 7 -> {
                    System.out.println("Logging out...");
                    currentUser = null;
                }
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 7);
    }

    private static void changeSeat() {
        displayRoutes();
        System.out.print("Select route number: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= routes.length || routes[idx] == null) {
            System.out.println("Invalid route!");
            return;
        }
        Route route = routes[idx];
        Bus bus = route.bus;

        // Display current bookings for this user
        boolean hasBooking = false;
        System.out.println("\nYour current bookings on this route:");
        for (int i = 0; i < bus.totalSeats; i++) {
            Passenger p = bus.bookings[i];
            if (p != null && isUserBooking(p)) {
                hasBooking = true;
                System.out.println("Seat " + (i + 1) + ": " + p.name);
            }
        }

        if (!hasBooking) {
            System.out.println("You don't have any bookings on this route!");
            return;
        }

        System.out.print("Enter your current seat number: ");
        int currentSeat = getIntInput();
        if (currentSeat <= 0 || currentSeat > bus.totalSeats ||
                bus.bookings[currentSeat - 1] == null ||
                !isUserBooking(bus.bookings[currentSeat - 1])) {
            System.out.println("Invalid seat number or this seat is not booked by you!");
            return;
        }

        // Show available seats
        System.out.println("\nAvailable seats:");
        for (int i = 0; i < bus.totalSeats; i++) {
            if (!bus.seats[i]) {
                System.out.println("Seat " + (i + 1));
            }
        }

        System.out.print("Enter new seat number: ");
        int newSeat = getIntInput();
        if (newSeat <= 0 || newSeat > bus.totalSeats || bus.seats[newSeat - 1]) {
            System.out.println("Invalid seat number or seat is already booked!");
            return;
        }

        // Move passenger to new seat
        Passenger passenger = bus.bookings[currentSeat - 1];
        bus.bookings[currentSeat - 1] = null;
        bus.seats[currentSeat - 1] = false;

        passenger.seatNumber = newSeat;
        bus.bookings[newSeat - 1] = passenger;
        bus.seats[newSeat - 1] = true;

        System.out.println("Seat changed successfully from " + currentSeat + " to " + newSeat + "!");
    }

    private static void updateUsername() {
        System.out.println("\n--- Update Username ---");
        System.out.println("Current username: " + currentUser.username);
        System.out.print("Enter new username: ");
        String newUsername = sc.nextLine();

        // Check if username is empty
        if (newUsername.trim().isEmpty()) {
            System.out.println("Username cannot be empty!");
            return;
        }

        // Check if new username already exists (except current user)
        boolean userExists = users.stream()
                .filter(u -> !u.equals(currentUser))
                .anyMatch(u -> u.username.equals(newUsername));

        if (userExists) {
            System.out.println("Username already exists. Please try another.");
            return;
        }

        // Update username
        String oldUsername = currentUser.username;
        currentUser.username = newUsername;
        System.out.println("Username updated successfully from '" + oldUsername + "' to '" + newUsername + "'!");

        try {
            User.saveUsersToFile(users, USERS_FILE);
        } catch (IOException e) {
            System.out.println("Error saving user data: " + e.getMessage());
        }
    }

    // Helper method to check if a booking belongs to the current user
    private static boolean isUserBooking(Passenger p) {
        // Simple check - if the passenger name contains the username
        // This is a simplification - in a real system you'd have a user ID in the
        // booking
        return p.name.toLowerCase().contains(currentUser.username.toLowerCase());
    }

    private static void searchRouteById() {
        System.out.print("Enter route ID to search: ");
        int routeId = getIntInput();
        Route found = routeSearchTree.search(routeId);
        if (found != null) {
            System.out.println("\nRoute Found:");
            System.out.printf("%-4s %-20s %-20s %-12s %-10s %-10s%n",
                    "ID", "Source", "Destination", "Time", "Distance", "Fare");
            System.out
                    .println("--------------------------------------------------------------------------------------");
            int fare = found.distance * 2;
            System.out.printf("%-4d %-20s %-20s %-12s %-10d Rs. %-10d%n",
                    found.routeId, found.source, found.destination,
                    "[" + found.time + "]", found.distance, fare);
        } else {
            System.out.println("Route with ID " + routeId + " not found!");
        }
    }

    private static void adminLogin() {
        System.out.print("Enter admin username: ");
        String username = sc.nextLine();
        System.out.print("Enter admin password: ");
        String password = sc.nextLine();

        // Find admin user
        Optional<User> adminOpt = users.stream()
                .filter(u -> u.username.equals(username) && u.password.equals(password) && u.isAdmin)
                .findFirst();

        if (adminOpt.isPresent()) {
            currentUser = adminOpt.get();
            System.out.println("Admin login successful! Welcome, " + currentUser.username + "!");
            adminPanel();
        } else {
            System.out.println("Invalid admin credentials.");
        }
    }

    private static void adminPanel() {
        int opt;
        do {
            System.out.println("\n--- Admin Panel ---");
            System.out.println("1. Add Route");
            System.out.println("2. View Routes");
            System.out.println("3. Update Route");
            System.out.println("4. Delete Route");
            System.out.println("5. Display Route ");
            System.out.println("6. View All Bookings");
            System.out.println("7. Manage Users");
            System.out.println("8. Logout");
            System.out.print("Choose option: ");
            opt = getIntInput();

            switch (opt) {
                case 1 -> addRoute();
                case 2 -> displayRoutes();
                case 3 -> updateRoute();
                case 4 -> deleteRoute();
                case 5 -> displayRouteBST();
                case 6 -> viewAllBookings();
                case 7 -> manageUsers();
                case 8 -> {
                    System.out.println("Logging out of admin panel...");
                    currentUser = null;
                }
                default -> System.out.println("Invalid option. Try again!");
            }
        } while (opt != 8);
    }

    private static void manageUsers() {
        int choice;
        do {
            System.out.println("\n--- User Management ---");
            System.out.println("1. View All Users");
            System.out.println("2. Add New User");
            System.out.println("3. Delete User");
            System.out.println("4. Back to Admin Panel");
            System.out.print("Enter your choice: ");
            choice = getIntInput();

            switch (choice) {
                case 1 -> viewAllUsers();
                case 2 -> addNewUser();
                case 3 -> deleteUser();
                case 4 -> System.out.println("Returning to Admin Panel...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 4);
    }

    private static void viewAllUsers() {
        System.out.println("\nRegistered Users:");
        System.out.printf("%-5s %-20s %-10s%n", "No.", "Username", "Role");
        System.out.println("------------------------------------------");
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            System.out.printf("%-5d %-20s %-10s%n",
                    i + 1, user.username, user.isAdmin ? "Admin" : "User");
        }
    }

    private static void addNewUser() {
        System.out.print("Enter new username: ");
        String username = sc.nextLine();

        // Check if username already exists
        boolean userExists = users.stream().anyMatch(u -> u.username.equals(username));
        if (userExists) {
            System.out.println("Username already exists. Please try another.");
            return;
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        System.out.print("Make this user an admin? (y/n): ");
        String adminChoice = sc.nextLine();
        boolean isAdmin = adminChoice.equalsIgnoreCase("y");

        // Create and add new user
        User newUser = new User(username, password, isAdmin);
        users.add(newUser);
        System.out.println("User added successfully.");

        try {
            User.saveUsersToFile(users, USERS_FILE);
        } catch (IOException e) {
            System.out.println("Error saving user data: " + e.getMessage());
        }
    }

    private static void deleteUser() {
        viewAllUsers();
        System.out.print("Enter user number to delete: ");
        int idx = getIntInput() - 1;

        if (idx < 0 || idx >= users.size()) {
            System.out.println("Invalid user number!");
            return;
        }

        User userToDelete = users.get(idx);

        // Prevent deleting current user or last admin
        if (userToDelete == currentUser) {
            System.out.println("Cannot delete current logged-in user!");
            return;
        }

        if (userToDelete.isAdmin && users.stream().filter(u -> u.isAdmin).count() <= 1) {
            System.out.println("Cannot delete the last admin user!");
            return;
        }

        users.remove(idx);
        System.out.println("User deleted successfully.");

        try {
            User.saveUsersToFile(users, USERS_FILE);
        } catch (IOException e) {
            System.out.println("Error saving user data: " + e.getMessage());
        }
    }

    private static void displayRouteBST() {
        System.out.println("\nRoute BST (In-order Traversal):");
        System.out.printf("%-4s %-20s %-20s %-12s %-10s %-10s%n",
                "ID", "Source", "Destination", "Time", "Distance", "Fare");
        System.out.println("----------------------------------------------------------------------------------------");
        routeSearchTree.inOrderTraversalWithFare();
    }

    private static void addRoute() {
        System.out.print("Enter Route ID: ");
        int id = getIntInput();
        if (routeSearchTree.search(id) != null) {
            System.out.println("Route ID " + id + " already exists!");
            return;
        }
        System.out.print("Enter Source: ");
        String src = sc.nextLine();
        System.out.print("Enter Destination: ");
        String dst = sc.nextLine();
        System.out.print("Enter Time (e.g., 10:30 AM): ");
        String tm = sc.nextLine();
        System.out.print("Enter Distance (in km): ");
        int dist = getIntInput();

        for (int i = 0; i < routes.length; i++) {
            if (routes[i] == null) {
                Route r = new Route(id, src, dst, tm, dist);
                routes[i] = r;
                routeSearchTree.insert(r);
                System.out.println("Route added successfully.");
                return;
            }
        }
        System.out.println("Route list is full!");
    }

    private static void updateRoute() {
        displayRoutes();
        System.out.print("Enter route number to update: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= routes.length || routes[idx] == null) {
            System.out.println("Invalid route number!");
            return;
        }
        Route r = routes[idx];
        routeSearchTree.delete(r.routeId);

        System.out.println("Leave field blank to keep old value.");
        System.out.print("New Source (" + r.source + "): ");
        String s = sc.nextLine();
        if (!s.isBlank())
            r.source = s;
        System.out.print("New Destination (" + r.destination + "): ");
        String d = sc.nextLine();
        if (!d.isBlank())
            r.destination = d;
        System.out.print("New Time (" + r.time + "): ");
        String t = sc.nextLine();
        if (!t.isBlank())
            r.time = t;
        System.out.print("New Distance (" + r.distance + "): ");
        String distStr = sc.nextLine();
        if (!distStr.isBlank()) {
            try {
                r.distance = Integer.parseInt(distStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid distance. Keeping old.");
            }
        }

        routeSearchTree.insert(r);
        System.out.println("Route updated successfully!");
    }

    private static void deleteRoute() {
        displayRoutes();
        System.out.print("Enter route number to delete: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= routes.length || routes[idx] == null) {
            System.out.println("Invalid route number!");
            return;
        }
        routeSearchTree.delete(routes[idx].routeId);
        routes[idx] = null;
        System.out.println("Route deleted successfully!");
    }

    private static void displayRoutes() {
        System.out.println("\nAvailable Routes:\n");
        System.out.printf("%-4s %-4s %-20s %-20s %-12s %-10s %-10s%n",
                "No.", "ID", "Source", "Destination", "Time", "Distance", "Fare");
        System.out
                .println("-------------------------------------------------------------------------------------------");
        for (int i = 0; i < routes.length; i++) {
            if (routes[i] != null) {
                Route r = routes[i];
                int fare = r.distance * 2;
                System.out.printf("%-4d %-4d %-20s %-20s %-12s %-10d Rs. %-10d%n",
                        i + 1, r.routeId, r.source, r.destination, "[" + r.time + "]", r.distance, fare);
            }
        }
    }

    private static void bookSeat() {
        displayRoutes();
        System.out.print("Select route number: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= routes.length || routes[idx] == null) {
            System.out.println("Invalid route!");
            return;
        }
        Route route = routes[idx];
        Bus bus = route.bus;

        System.out.print("Enter passenger name: ");
        String name = sc.nextLine();
        System.out.print("Enter age: ");
        int age = getIntInput();

        for (int i = 0; i < bus.totalSeats; i++) {
            if (!bus.seats[i]) {
                bus.seats[i] = true;
                Passenger p = new Passenger(name, age, i + 1);
                bus.bookings[i] = p;

                int fare = route.distance * 2;
                System.out.println("\n--- Ticket ---");
                System.out.println("Passenger: " + name);
                System.out.println("Age: " + age);
                System.out.println("Seat: " + (i + 1));
                System.out.println("From: " + route.source);
                System.out.println("To: " + route.destination);
                System.out.println("Departure: " + route.time);
                System.out.println("Fare: Rs. " + fare);
                System.out.println("-----------------\n");
                return;
            }
        }

        System.out.println("Bus is full! Adding to waitlist.");
        bus.waitlist.enqueue(new Passenger(name, age, -1));
    }

    private static void cancelBooking() {
        displayRoutes();
        System.out.print("Select route number: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= routes.length || routes[idx] == null) {
            System.out.println("Invalid route!");
            return;
        }
        Route route = routes[idx];
        Bus bus = route.bus;

        System.out.print("Enter seat number to cancel: ");
        int seat = getIntInput();
        if (seat > 0 && seat <= bus.totalSeats && bus.bookings[seat - 1] != null) {
            Passenger removed = bus.bookings[seat - 1];
            bus.bookings[seat - 1] = null;
            bus.seats[seat - 1] = false;
            System.out.println("Booking cancelled for seat: " + seat + " (" + removed.name + ")");

            if (!bus.waitlist.isEmpty()) {
                Passenger p = bus.waitlist.dequeue();
                p.seatNumber = seat;
                bus.seats[seat - 1] = true;
                bus.bookings[seat - 1] = p;
                System.out.println("Seat assigned to waitlisted passenger: " + p.name);
            }
        } else {
            System.out.println("No booking found for this seat.");
        }
    }

    private static void viewSeatLayout() {
        displayRoutes();
        System.out.print("Select route number: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= routes.length || routes[idx] == null) {
            System.out.println("Invalid route!");
            return;
        }
        Bus bus = routes[idx].bus;
        System.out.println("\nSeat Layout:");
        for (int i = 0; i < bus.totalSeats; i++) {
            System.out.println("Seat " + (i + 1) + ": " + (bus.seats[i] ? "Booked" : "Available"));
        }
    }

    private static void viewAllBookings() {
        System.out.println("\n--- View Bookings ---");
        System.out.println("1. View all bookings");
        System.out.println("2. View bookings for a specific route ID");
        System.out.print("Enter your choice: ");
        int choice = getIntInput();

        if (choice == 1) {
            // Original functionality - show all bookings
            displayAllBookings();
        } else if (choice == 2) {
            // New functionality - show bookings for specific route ID
            System.out.print("Enter route ID: ");
            int routeId = getIntInput();

            boolean routeFound = false;
            for (Route route : routes) {
                if (route != null && route.routeId == routeId) {
                    routeFound = true;
                    displayRouteBookings(route);
                    break;
                }
            }

            if (!routeFound) {
                System.out.println("Route with ID " + routeId + " not found!");
            }
        } else {
            System.out.println("Invalid choice!");
        }
    }

    // Helper method to display bookings for all routes
    private static void displayAllBookings() {
        boolean noBookingsAtAll = true;

        for (Route route : routes) {
            if (route != null) {
                boolean hasBookings = displayRouteBookings(route);
                if (hasBookings) {
                    noBookingsAtAll = false;
                }
            }
        }

        if (noBookingsAtAll) {
            System.out.println("\nNo bookings found in the system.");
        }
    }

    // Helper method to display bookings for a specific route
    // Returns true if bookings exist for this route, false otherwise
    private static boolean displayRouteBookings(Route route) {
        System.out.println("\nRoute ID: " + route.routeId + " - " +
                route.source + " → " + route.destination +
                " [" + route.time + "]");

        boolean hasBookings = false;
        for (int i = 0; i < route.bus.totalSeats; i++) {
            if (route.bus.bookings[i] != null) {
                if (!hasBookings) {
                    System.out.println("Bookings:");
                    hasBookings = true;
                }
                Passenger p = route.bus.bookings[i];
                System.out.println("Seat " + (i + 1) + ": " + p.name +
                        " (Age: " + p.age + ")");
            }
        }

        if (!hasBookings) {
            System.out.println("No bookings for this route.");
        }

        // Check waitlist - simplified to just show if there are people in waitlist
        if (!route.bus.waitlist.isEmpty()) {
            System.out.println("There are passengers in the waitlist for this route.");
        }

        return hasBookings;
    }

    private static void loadRoutesFromFile() throws IOException {
        List<Route> loadedRoutes = Route.loadRoutesFromFile(ROUTES_FILE);
        for (int i = 0; i < loadedRoutes.size(); i++) {
            routes[i] = loadedRoutes.get(i);
            routeSearchTree.insert(routes[i]);
        }
    }

    private static void saveRoutesToFile() throws IOException {
        List<Route> routeList = new ArrayList<>();
        for (Route route : routes) {
            if (route != null) {
                routeList.add(route);
            }
        }
        Route.saveRoutesToFile(routeList, ROUTES_FILE);
    }

    private static void loadBookingsFromFile() throws IOException {
        List<BookingRecord> bookings = BookingRecord.loadBookingsFromFile(BOOKINGS_FILE);
        for (BookingRecord booking : bookings) {
            for (Route route : routes) {
                if (route != null && route.source.equals(booking.source)
                        && route.destination.equals(booking.destination)) {
                    route.bus.bookings[booking.seatNumber - 1] = new Passenger(booking.passengerName,
                            booking.passengerAge, booking.seatNumber);
                    route.bus.seats[booking.seatNumber - 1] = true;
                }
            }
        }
    }

    private static void saveBookingsToFile() throws IOException {
        List<BookingRecord> bookingList = new ArrayList<>();
        for (Route route : routes) {
            if (route != null) {
                for (int i = 0; i < route.bus.totalSeats; i++) {
                    if (route.bus.bookings[i] != null) {
                        Passenger p = route.bus.bookings[i];
                        bookingList.add(new BookingRecord(route.source, route.destination, route.time, route.distance,
                                p.name, p.age, p.seatNumber));
                    }
                }
            }
        }
        BookingRecord.saveBookingsToFile(bookingList, BOOKINGS_FILE);
    }
}