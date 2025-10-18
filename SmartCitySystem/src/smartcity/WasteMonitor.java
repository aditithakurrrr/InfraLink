package smartcity;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

public class WasteMonitor {
    private static WasteMonitor instance;
    private ScheduledExecutorService scheduler;
    private Map<String, BinData> binData;
    private List<PickupSchedule> pickupSchedules;
    
    private WasteMonitor() {
        this.binData = new ConcurrentHashMap<>();
        this.pickupSchedules = new ArrayList<>();
        this.scheduler = Executors.newScheduledThreadPool(2);
        initializeDatabase();
        startMonitoring();
    }
    
    public static synchronized WasteMonitor getInstance() {
        if (instance == null) {
            instance = new WasteMonitor();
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
                    stmt.execute("CREATE TABLE IF NOT EXISTS smart_bins (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "bin_id VARCHAR(50), " +
                            "location VARCHAR(100), " +
                            "fill_level INT, " +
                            "status VARCHAR(20), " +
                            "last_emptied TIMESTAMP, " +
                            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                    
                    stmt.execute("CREATE TABLE IF NOT EXISTS pickup_schedules (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "bin_id VARCHAR(50), " +
                            "scheduled_time TIMESTAMP, " +
                            "status VARCHAR(20), " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                }
            }
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }
    
    private void startMonitoring() {
        // Simulate bin monitoring every 45 seconds
        scheduler.scheduleAtFixedRate(() -> {
            updateBinData();
        }, 0, 45, TimeUnit.SECONDS);
        
        // Check for pickup alerts every minute
        scheduler.scheduleAtFixedRate(() -> {
            checkPickupAlerts();
        }, 0, 1, TimeUnit.MINUTES);
    }
    
    private void updateBinData() {
        String[] binIds = {"A-001", "A-002", "B-001", "B-002", "C-001", "C-002", "C-003"};
        String[] locations = {"Main Street", "University Ave", "Central Plaza", "Downtown", "Highway 101", "Park District", "Shopping Mall"};
        
        for (int i = 0; i < binIds.length; i++) {
            BinData data = new BinData();
            data.binId = binIds[i];
            data.location = locations[i];
            data.fillLevel = (int)(Math.random() * 100);
            
            if (data.fillLevel > 90) {
                data.status = "full";
            } else if (data.fillLevel > 70) {
                data.status = "almost_full";
            } else {
                data.status = "normal";
            }
            
            binData.put(binIds[i], data);
            saveBinData(data);
        }
    }
    
    private void saveBinData(BinData data) {
        try (Connection conn = MySqlDatabase.connect(
                Env.get("MYSQL_HOST", "localhost"),
                Env.get("MYSQL_PORT", "3306"),
                Env.get("MYSQL_DB", "smartcity"),
                Env.get("MYSQL_USER", "root"),
                Env.get("MYSQL_PASSWORD", ""))) {
            
            if (conn != null) {
                String sql = "INSERT INTO smart_bins (bin_id, location, fill_level, status) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, data.binId);
                    pstmt.setString(2, data.location);
                    pstmt.setInt(3, data.fillLevel);
                    pstmt.setString(4, data.status);
                    pstmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to save bin data: " + e.getMessage());
        }
    }
    
    private void checkPickupAlerts() {
        for (BinData data : binData.values()) {
            if ("full".equals(data.status)) {
                System.out.println("ALERT: Bin " + data.binId + " at " + data.location + " needs immediate pickup!");
            }
        }
    }
    
    public Map<String, BinData> getCurrentBinStatus() {
        return new HashMap<>(binData);
    }
    
    public boolean schedulePickup(String binId, java.util.Date scheduledTime) {
        try (Connection conn = MySqlDatabase.connect(
                Env.get("MYSQL_HOST", "localhost"),
                Env.get("MYSQL_PORT", "3306"),
                Env.get("MYSQL_DB", "smartcity"),
                Env.get("MYSQL_USER", "root"),
                Env.get("MYSQL_PASSWORD", ""))) {
            
            if (conn != null) {
                String sql = "INSERT INTO pickup_schedules (bin_id, scheduled_time, status) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, binId);
                    pstmt.setTimestamp(2, new Timestamp(scheduledTime.getTime()));
                    pstmt.setString(3, "scheduled");
                    pstmt.executeUpdate();
                }
                
                PickupSchedule schedule = new PickupSchedule();
                schedule.binId = binId;
                schedule.scheduledTime = scheduledTime;
                schedule.status = "scheduled";
                pickupSchedules.add(schedule);
                
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Failed to schedule pickup: " + e.getMessage());
        }
        return false;
    }
    
    public List<PickupSchedule> getPickupSchedules() {
        return new ArrayList<>(pickupSchedules);
    }
    
    public List<BinData> getBinsNeedingPickup() {
        List<BinData> needsPickup = new ArrayList<>();
        for (BinData data : binData.values()) {
            if ("full".equals(data.status) || "almost_full".equals(data.status)) {
                needsPickup.add(data);
            }
        }
        return needsPickup;
    }
    
    public void shutdown() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
    
    public static class BinData {
        public String binId;
        public String location;
        public int fillLevel;
        public String status;
        public java.util.Date lastEmptied;
        public java.util.Date timestamp;
        
        public BinData() {
            this.timestamp = new java.util.Date();
        }
    }
    
    public static class PickupSchedule {
        public String binId;
        public java.util.Date scheduledTime;
        public String status;
        public java.util.Date createdAt;
        
        public PickupSchedule() {
            this.createdAt = new java.util.Date();
        }
    }
}
