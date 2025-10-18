package smartcity;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

public class TrafficMonitor {
    private static TrafficMonitor instance;
    private ScheduledExecutorService scheduler;
    private Map<String, TrafficData> trafficData;
    
    private TrafficMonitor() {
        this.trafficData = new ConcurrentHashMap<>();
        this.scheduler = Executors.newScheduledThreadPool(2);
        initializeDatabase();
        startMonitoring();
    }
    
    public static synchronized TrafficMonitor getInstance() {
        if (instance == null) {
            instance = new TrafficMonitor();
        }
        return instance;
    }
    
    private void initializeDatabase() {
        try (Connection conn = MySqlDatabase.connect(
                Env.get("MYSQL_HOST", "localhost"),
                Env.get("MYSQL_PORT", "3306"),
                Env.get("MYSQL_DB", "smartcity"),
                Env.get("MYSQL_USER", "root"),
                Env.get("MYSQL_PASSWORD", ""))) {
            
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("CREATE TABLE IF NOT EXISTS traffic_data (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "location VARCHAR(100), " +
                            "traffic_level VARCHAR(20), " +
                            "vehicle_count INT, " +
                            "avg_speed DECIMAL(5,2), " +
                            "signal_status VARCHAR(20), " +
                            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                    
                    stmt.execute("CREATE TABLE IF NOT EXISTS signal_optimizations (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "location VARCHAR(100), " +
                            "action VARCHAR(100), " +
                            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                }
            }
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }
    
    private void startMonitoring() {
        // Simulate traffic monitoring every 30 seconds
        scheduler.scheduleAtFixedRate(() -> {
            updateTrafficData();
        }, 0, 30, TimeUnit.SECONDS);
        
        // Auto-optimize signals every 2 minutes
        scheduler.scheduleAtFixedRate(() -> {
            autoOptimizeSignals();
        }, 0, 2, TimeUnit.MINUTES);
    }
    
    private void updateTrafficData() {
        String[] locations = {"Main Street", "Highway 101", "Downtown", "University Ave", "Central Plaza"};
        
        for (String location : locations) {
            TrafficData data = new TrafficData();
            data.location = location;
            data.vehicleCount = (int)(Math.random() * 200) + 50;
            data.avgSpeed = Math.random() * 60 + 20;
            
            if (data.vehicleCount > 150) {
                data.trafficLevel = "heavy";
                data.signalStatus = "extended_green";
            } else if (data.vehicleCount > 100) {
                data.trafficLevel = "moderate";
                data.signalStatus = "normal";
            } else {
                data.trafficLevel = "light";
                data.signalStatus = "normal";
            }
            
            trafficData.put(location, data);
            saveTrafficData(data);
        }
    }
    
    private void saveTrafficData(TrafficData data) {
        try (Connection conn = MySqlDatabase.connect(
                Env.get("MYSQL_HOST", "localhost"),
                Env.get("MYSQL_PORT", "3306"),
                Env.get("MYSQL_DB", "smartcity"),
                Env.get("MYSQL_USER", "root"),
                Env.get("MYSQL_PASSWORD", ""))) {
            
            if (conn != null) {
                String sql = "INSERT INTO traffic_data (location, traffic_level, vehicle_count, avg_speed, signal_status) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, data.location);
                    pstmt.setString(2, data.trafficLevel);
                    pstmt.setInt(3, data.vehicleCount);
                    pstmt.setDouble(4, data.avgSpeed);
                    pstmt.setString(5, data.signalStatus);
                    pstmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to save traffic data: " + e.getMessage());
        }
    }
    
    public Map<String, TrafficData> getCurrentTrafficStatus() {
        return new HashMap<>(trafficData);
    }
    
    public boolean optimizeSignals(String location) {
        try (Connection conn = MySqlDatabase.connect(
                Env.get("MYSQL_HOST", "localhost"),
                Env.get("MYSQL_PORT", "3306"),
                Env.get("MYSQL_DB", "smartcity"),
                Env.get("MYSQL_USER", "root"),
                Env.get("MYSQL_PASSWORD", ""))) {
            
            if (conn != null) {
                String sql = "INSERT INTO signal_optimizations (location, action) VALUES (?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, location);
                    pstmt.setString(2, "Manual optimization triggered");
                    pstmt.executeUpdate();
                }
                
                // Update signal status
                TrafficData data = trafficData.get(location);
                if (data != null) {
                    data.signalStatus = "optimized";
                    trafficData.put(location, data);
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to optimize signals: " + e.getMessage());
        }
        return false;
    }
    
    private void autoOptimizeSignals() {
        for (Map.Entry<String, TrafficData> entry : trafficData.entrySet()) {
            TrafficData data = entry.getValue();
            if ("heavy".equals(data.trafficLevel) && !"extended_green".equals(data.signalStatus)) {
                data.signalStatus = "extended_green";
                System.out.println("Auto-optimized signals for " + data.location);
            }
        }
    }
    
    public void shutdown() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
    
    public static class TrafficData {
        public String location;
        public String trafficLevel;
        public int vehicleCount;
        public double avgSpeed;
        public String signalStatus;
        public java.util.Date timestamp;
        
        public TrafficData() {
            this.timestamp = new java.util.Date();
        }
    }
}
