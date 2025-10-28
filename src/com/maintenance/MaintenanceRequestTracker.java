package com.maintenance;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.util.Scanner;


public class MaintenanceRequestTracker {
    // === DB CONFIG - change these to your MySQL credentials ===
    private static final String DB_URL = "jdbc:mysql://localhost:3306/maintenance_db";
    private static final String DB_USER = "root";        // <-- change if needed
    private static final String DB_PASS = "suryaprabhaP2007";            // <-- put your password here

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Maintenance Request Tracker ===");
        int ch;
        while (true) {
            showMenu();
            try {
                ch = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Enter a valid number.");
                continue;
            }
            switch (ch) {
                case 1: addUser(); break;
                case 2: addTechnician(); break;
                case 3: addRequest(); break;
                case 4: viewRequests(); break;
                case 5: viewTechnicians(); break;
                case 6: assignTechnician(); break;
                case 7: updateStatus(); break;
                case 8: deleteRequest(); break;
                case 9: System.out.println("Exiting..."); closeScanner(); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\nMenu:");
        System.out.println("1. Add User (Citizen/Admin)");
        System.out.println("2. Add Technician");
        System.out.println("3. Add Maintenance Request");
        System.out.println("4. View All Requests");
        System.out.println("5. View Technicians");
        System.out.println("6. Assign Technician to Request");
        System.out.println("7. Update Request Status");
        System.out.println("8. Delete Request");
        System.out.println("9. Exit");
        System.out.print("Choose an option: ");
    }

    // === Database connection helper ===
    private static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ce) {
            System.out.println("MySQL JDBC Driver not found. Add connector jar to project.");
            ce.printStackTrace();
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // === 1. Add user ===
    private static void addUser() {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter role (user/admin): ");
        String role = sc.nextLine();
        String sql = "INSERT INTO users (name, email, role) VALUES (?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, role);
            ps.executeUpdate();
            System.out.println("User added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding user: " + e.getMessage());
        }
    }

    // === 2. Add technician ===
    private static void addTechnician() {
        System.out.print("Technician name: ");
        String name = sc.nextLine();
        System.out.print("Contact number: ");
        String contact = sc.nextLine();
        String sql = "INSERT INTO technicians (name, contact) VALUES (?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, contact);
            ps.executeUpdate();
            System.out.println("Technician added.");
        } catch (SQLException e) {
            System.out.println("Error adding technician: " + e.getMessage());
        }
    }

    // === 3. Add maintenance request ===
    private static void addRequest() {
        System.out.print("Enter User ID (reporter): ");
        int userId = Integer.parseInt(sc.nextLine());
        System.out.print("Enter issue description: ");
        String desc = sc.nextLine();
        String sql = "INSERT INTO requests (user_id, description, date, status) VALUES (?, ?, CURDATE(), 'Pending')";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, desc);
            ps.executeUpdate();
            System.out.println("Request submitted successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding request: " + e.getMessage());
        }
    }

    // === 4. View all requests ===
    private static void viewRequests() {
        String sql = "SELECT r.id, u.name AS user_name, r.description, r.status, r.date, t.name AS tech_name " +
                     "FROM requests r LEFT JOIN users u ON r.user_id = u.id " +
                     "LEFT JOIN technicians t ON r.technician_id = t.id ORDER BY r.date DESC";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nID | User | Description | Status | Date | Technician");
            System.out.println("--------------------------------------------------------------");
            while (rs.next()) {
                int id = rs.getInt("id");
                String user = rs.getString("user_name");
                String desc = rs.getString("description");
                String status = rs.getString("status");
                Date date = rs.getDate("date");
                String tech = rs.getString("tech_name");
                System.out.printf("%d | %s | %s | %s | %s | %s%n", id, safe(user), safe(desc), safe(status), date, safe(tech));
            }
        } catch (SQLException e) {
            System.out.println("Error viewing requests: " + e.getMessage());
        }
    }

    // === 5. View technicians ===
    private static void viewTechnicians() {
        String sql = "SELECT * FROM technicians";
        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nTechID | Name | Contact");
            System.out.println("------------------------------");
            while (rs.next()) {
                System.out.printf("%d | %s | %s%n", rs.getInt("id"), rs.getString("name"), rs.getString("contact"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching technicians: " + e.getMessage());
        }
    }

    // === 6. Assign technician ===
    private static void assignTechnician() {
        System.out.print("Enter Request ID to assign: ");
        int reqId = Integer.parseInt(sc.nextLine());
        System.out.print("Enter Technician ID: ");
        int techId = Integer.parseInt(sc.nextLine());
        String sql = "UPDATE requests SET technician_id = ?, status = 'In Progress' WHERE id = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, techId);
            ps.setInt(2, reqId);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Technician assigned and status updated to In Progress.");
            else System.out.println("Request ID not found.");
        } catch (SQLException e) {
            System.out.println("Error assigning technician: " + e.getMessage());
        }
    }

    // === 7. Update status ===
    private static void updateStatus() {
        System.out.print("Enter Request ID to update: ");
        int reqId = Integer.parseInt(sc.nextLine());
        System.out.print("Enter new status (Pending/In Progress/Completed): ");
        String status = sc.nextLine();
        String sql = "UPDATE requests SET status = ? WHERE id = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reqId);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Status updated.");
            else System.out.println("Request not found.");
        } catch (SQLException e) {
            System.out.println("Error updating status: " + e.getMessage());
        }
    }

    // === 8. Delete request ===
    private static void deleteRequest() {
        System.out.print("Enter Request ID to delete: ");
        int id = Integer.parseInt(sc.nextLine());
        String sql = "DELETE FROM requests WHERE id = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Request deleted.");
            else System.out.println("No request with that ID.");
        } catch (SQLException e) {
            System.out.println("Error deleting request: " + e.getMessage());
        }
    }

    // Utility to avoid printing null
    private static String safe(String s) {
        return s == null ? "-" : s;
    }

    private static void closeScanner() {
        try { sc.close(); } catch (Exception ignored) {}
    }
}
