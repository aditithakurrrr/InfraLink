import java.sql.*;
import java.util.Random;

import java.util.Scanner;

public class PopulateDatabase {
    public static void main(String[] args) {
        String host = "localhost";
        String port = "3306";
        String database = "smartcity";
        String user = "root";
        
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter MySQL root password (or press Enter if no password): ");
        String password = scanner.nextLine();
        scanner.close();
        
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&serverTimezone=UTC", 
                user, password)) {
            
            System.out.println("Connected to MySQL successfully");
            
            Random random = new Random();
            
            // Populate traffic_data
            String[] locations = {"Main Street", "Highway 101", "Downtown", "University Ave", "Central Plaza"};
            for (String location : locations) {
                int vehicleCount = random.nextInt(200) + 50;
                double avgSpeed = random.nextDouble() * 60 + 20;
                String trafficLevel = vehicleCount > 150 ? "heavy" : (vehicleCount > 100 ? "moderate" : "light");
                String signalStatus = trafficLevel.equals("heavy") ? "extended_green" : "normal";
                
                String sql = "INSERT INTO traffic_data (location, traffic_level, vehicle_count, avg_speed, signal_status) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, location);
                    pstmt.setString(2, trafficLevel);
                    pstmt.setInt(3, vehicleCount);
                    pstmt.setDouble(4, avgSpeed);
                    pstmt.setString(5, signalStatus);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("✓ Populated traffic_data");
            
            // Populate smart_bins
            String[] binIds = {"A-001", "A-002", "B-001", "B-002", "C-001", "C-002", "C-003"};
            String[] binLocations = {"Main Street", "University Ave", "Central Plaza", "Downtown", "Highway 101", "Park District", "Shopping Mall"};
            for (int i = 0; i < binIds.length; i++) {
                int fillLevel = random.nextInt(100);
                String status = fillLevel > 90 ? "full" : (fillLevel > 70 ? "almost_full" : "normal");
                
                String sql = "INSERT INTO smart_bins (bin_id, location, fill_level, status) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, binIds[i]);
                    pstmt.setString(2, binLocations[i]);
                    pstmt.setInt(3, fillLevel);
                    pstmt.setString(4, status);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("✓ Populated smart_bins");
            
            // Populate emergency_units
            String[] unitTypes = {"Ambulance", "Fire Truck", "Police Car", "Rescue Unit"};
            String[] unitLocations = {"Station A", "Station B", "Station C", "Station D"};
            for (int i = 0; i < 8; i++) {
                String unitId = "UNIT-" + String.format("%03d", i + 1);
                String unitType = unitTypes[i % unitTypes.length];
                String location = unitLocations[i % unitLocations.length];
                String status = random.nextBoolean() ? "available" : "dispatched";
                
                String sql = "INSERT INTO emergency_units (unit_id, unit_type, status, location) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, unitId);
                    pstmt.setString(2, unitType);
                    pstmt.setString(3, status);
                    pstmt.setString(4, location);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("✓ Populated emergency_units");
            
            // Populate emergency_calls
            String[] emergencyTypes = {"Medical", "Fire", "Police", "Rescue"};
            String[] priorities = {"low", "medium", "high", "critical"};
            String[] callLocations = {"Main Street", "University Ave", "Central Plaza", "Downtown", "Highway 101"};
            
            for (int i = 0; i < 3; i++) {
                String callId = "CALL-" + System.currentTimeMillis() + "-" + i;
                String emergencyType = emergencyTypes[random.nextInt(emergencyTypes.length)];
                String priority = priorities[random.nextInt(priorities.length)];
                String location = callLocations[random.nextInt(callLocations.length)];
                String status = "received";
                
                String sql = "INSERT INTO emergency_calls (call_id, caller_name, caller_phone, location, emergency_type, priority, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, callId);
                    pstmt.setString(2, "Anonymous");
                    pstmt.setString(3, "***-***-" + random.nextInt(10000));
                    pstmt.setString(4, location);
                    pstmt.setString(5, emergencyType);
                    pstmt.setString(6, priority);
                    pstmt.setString(7, status);
                    pstmt.executeUpdate();
                }
            }
            System.out.println("✓ Populated emergency_calls");
            
            System.out.println("\n✅ Database populated successfully!");
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

