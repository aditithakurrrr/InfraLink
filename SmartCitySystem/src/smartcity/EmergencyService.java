package smartcity;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

public class EmergencyService {
    private static EmergencyService instance;
    private ScheduledExecutorService scheduler;
    private Map<String, EmergencyCall> activeCalls;
    private Map<String, EmergencyUnit> availableUnits;
    private List<EmergencyResponse> responses;
    
    private EmergencyService() {
        this.activeCalls = new ConcurrentHashMap<>();
        this.availableUnits = new ConcurrentHashMap<>();
        this.responses = new ArrayList<>();
        this.scheduler = Executors.newScheduledThreadPool(3);
        initializeDatabase();
        initializeUnits();
        startMonitoring();
    }
    
    public static synchronized EmergencyService getInstance() {
        if (instance == null) {
            instance = new EmergencyService();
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
                    stmt.execute("CREATE TABLE IF NOT EXISTS emergency_calls (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "call_id VARCHAR(50), " +
                            "caller_name VARCHAR(100), " +
                            "caller_phone VARCHAR(20), " +
                            "location VARCHAR(200), " +
                            "emergency_type VARCHAR(50), " +
                            "priority VARCHAR(20), " +
                            "status VARCHAR(20), " +
                            "assigned_unit VARCHAR(50), " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                    
                    stmt.execute("CREATE TABLE IF NOT EXISTS emergency_units (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "unit_id VARCHAR(50), " +
                            "unit_type VARCHAR(50), " +
                            "status VARCHAR(20), " +
                            "location VARCHAR(100), " +
                            "last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                    
                    stmt.execute("CREATE TABLE IF NOT EXISTS emergency_responses (" +
                            "id INT PRIMARY KEY AUTO_INCREMENT, " +
                            "call_id VARCHAR(50), " +
                            "unit_id VARCHAR(50), " +
                            "response_time DECIMAL(5,2), " +
                            "status VARCHAR(20), " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                }
            }
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }
    
    private void initializeUnits() {
        String[] unitTypes = {"Ambulance", "Fire Truck", "Police Car", "Rescue Unit"};
        String[] locations = {"Station A", "Station B", "Station C", "Station D"};
        
        for (int i = 0; i < 8; i++) {
            EmergencyUnit unit = new EmergencyUnit();
            unit.unitId = "UNIT-" + String.format("%03d", i + 1);
            unit.unitType = unitTypes[i % unitTypes.length];
            unit.status = "available";
            unit.location = locations[i % locations.length];
            availableUnits.put(unit.unitId, unit);
        }
    }
    
    private void startMonitoring() {
        // Monitor active calls every 30 seconds
        scheduler.scheduleAtFixedRate(() -> {
            updateCallStatus();
        }, 0, 30, TimeUnit.SECONDS);
        
        // Update unit locations every minute
        scheduler.scheduleAtFixedRate(() -> {
            updateUnitLocations();
        }, 0, 1, TimeUnit.MINUTES);
        
        // Generate random emergency calls occasionally
        scheduler.scheduleAtFixedRate(() -> {
            if (Math.random() < 0.3) { // 30% chance every 2 minutes
                generateRandomEmergency();
            }
        }, 0, 2, TimeUnit.MINUTES);
    }
    
    private void updateCallStatus() {
        for (EmergencyCall call : activeCalls.values()) {
            if ("dispatched".equals(call.status)) {
                // Simulate response time
                long timeSinceDispatch = System.currentTimeMillis() - call.createdAt.getTime();
                if (timeSinceDispatch > 300000) { // 5 minutes
                    call.status = "responded";
                    System.out.println("Emergency " + call.callId + " has been responded to");
                }
            }
        }
    }
    
    private void updateUnitLocations() {
        String[] locations = {"Station A", "Station B", "Station C", "Station D", "On Route", "At Scene"};
        for (EmergencyUnit unit : availableUnits.values()) {
            if ("available".equals(unit.status)) {
                unit.location = locations[(int)(Math.random() * locations.length)];
            }
        }
    }
    
    private void generateRandomEmergency() {
        String[] types = {"Medical", "Fire", "Police", "Rescue"};
        String[] locations = {"Main Street", "University Ave", "Central Plaza", "Downtown", "Highway 101"};
        String[] priorities = {"low", "medium", "high", "critical"};
        
        EmergencyCall call = new EmergencyCall();
        call.callId = "CALL-" + System.currentTimeMillis();
        call.callerName = "Anonymous";
        call.callerPhone = "***-***-" + (int)(Math.random() * 10000);
        call.location = locations[(int)(Math.random() * locations.length)];
        call.emergencyType = types[(int)(Math.random() * types.length)];
        call.priority = priorities[(int)(Math.random() * priorities.length)];
        call.status = "received";
        
        activeCalls.put(call.callId, call);
        saveEmergencyCall(call);
        
        // Auto-dispatch if high priority
        if ("high".equals(call.priority) || "critical".equals(call.priority)) {
            dispatchUnit(call.callId);
        }
        
        System.out.println("New emergency call: " + call.emergencyType + " at " + call.location);
    }
    
    private void saveEmergencyCall(EmergencyCall call) {
        try (Connection conn = MySqlDatabase.connect(
                Env.get("MYSQL_HOST", "localhost"),
                Env.get("MYSQL_PORT", "3306"),
                Env.get("MYSQL_DB", "smartcity"),
                Env.get("MYSQL_USER", "root"),
                Env.get("MYSQL_PASSWORD", ""))) {
            
            if (conn != null) {
                String sql = "INSERT INTO emergency_calls (call_id, caller_name, caller_phone, location, emergency_type, priority, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, call.callId);
                    pstmt.setString(2, call.callerName);
                    pstmt.setString(3, call.callerPhone);
                    pstmt.setString(4, call.location);
                    pstmt.setString(5, call.emergencyType);
                    pstmt.setString(6, call.priority);
                    pstmt.setString(7, call.status);
                    pstmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to save emergency call: " + e.getMessage());
        }
    }
    
    public Map<String, EmergencyCall> getActiveCalls() {
        return new HashMap<>(activeCalls);
    }
    
    public Map<String, EmergencyUnit> getAvailableUnits() {
        return new HashMap<>(availableUnits);
    }
    
    public boolean createEmergency(String callerName, String callerPhone, String location, String emergencyType, String priority) {
        EmergencyCall call = new EmergencyCall();
        call.callId = "CALL-" + System.currentTimeMillis();
        call.callerName = callerName;
        call.callerPhone = callerPhone;
        call.location = location;
        call.emergencyType = emergencyType;
        call.priority = priority;
        call.status = "received";
        
        activeCalls.put(call.callId, call);
        saveEmergencyCall(call);
        
        // Auto-dispatch for high priority
        if ("high".equals(priority) || "critical".equals(priority)) {
            return dispatchUnit(call.callId);
        }
        
        return true;
    }
    
    public boolean dispatchUnit(String callId) {
        EmergencyCall call = activeCalls.get(callId);
        if (call == null) return false;
        
        // Find available unit
        EmergencyUnit availableUnit = null;
        for (EmergencyUnit unit : availableUnits.values()) {
            if ("available".equals(unit.status)) {
                availableUnit = unit;
                break;
            }
        }
        
        if (availableUnit != null) {
            call.status = "dispatched";
            call.assignedUnit = availableUnit.unitId;
            availableUnit.status = "dispatched";
            
            EmergencyResponse response = new EmergencyResponse();
            response.callId = callId;
            response.unitId = availableUnit.unitId;
            response.responseTime = calculateResponseTime(call.location, availableUnit.location);
            response.status = "en_route";
            responses.add(response);
            
            System.out.println("Dispatched " + availableUnit.unitId + " to " + call.location);
            return true;
        }
        
        return false;
    }
    
    private double calculateResponseTime(String callLocation, String unitLocation) {
        // Simple response time calculation (in minutes)
        return Math.random() * 10 + 2; // 2-12 minutes
    }
    
    public int getActiveCallsCount() {
        return activeCalls.size();
    }
    
    public int getAvailableUnitsCount() {
        int count = 0;
        for (EmergencyUnit unit : availableUnits.values()) {
            if ("available".equals(unit.status)) {
                count++;
            }
        }
        return count;
    }
    
    public double getAverageResponseTime() {
        if (responses.isEmpty()) return 0.0;
        
        double total = 0.0;
        for (EmergencyResponse response : responses) {
            total += response.responseTime;
        }
        return total / responses.size();
    }
    
    public void shutdown() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
    
    public static class EmergencyCall {
        public String callId;
        public String callerName;
        public String callerPhone;
        public String location;
        public String emergencyType;
        public String priority;
        public String status;
        public String assignedUnit;
        public java.util.Date createdAt;
        
        public EmergencyCall() {
            this.createdAt = new java.util.Date();
        }
    }
    
    public static class EmergencyUnit {
        public String unitId;
        public String unitType;
        public String status;
        public String location;
        public java.util.Date lastUpdate;
        
        public EmergencyUnit() {
            this.lastUpdate = new java.util.Date();
        }
    }
    
    public static class EmergencyResponse {
        public String callId;
        public String unitId;
        public double responseTime;
        public String status;
        public java.util.Date createdAt;
        
        public EmergencyResponse() {
            this.createdAt = new java.util.Date();
        }
    }
}
