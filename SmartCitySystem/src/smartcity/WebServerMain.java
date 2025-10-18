package smartcity;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.json.JSONObject;
import org.json.JSONArray;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.List;

public class WebServerMain {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(Env.get("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", new RootHandler(port));
        server.createContext("/api/info", new InfoHandler());
        server.createContext("/api/traffic", new TrafficHandler());
        server.createContext("/api/waste", new WasteHandler());
        server.createContext("/api/emergency", new EmergencyHandler());
        server.setExecutor(null);
        server.start();

        System.out.println("SmartCity web server running on http://localhost:" + port);
    }

    static class RootHandler implements HttpHandler {
        private final int port;
        
        public RootHandler(int port) {
            this.port = port;
        }
        
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            String html = getDashboardHTML(port);

            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            exchange.getResponseHeaders().add("Cache-Control", "no-cache, no-store, must-revalidate");
            exchange.getResponseHeaders().add("Pragma", "no-cache");
            exchange.getResponseHeaders().add("Expires", "0");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
        
        private String getDashboardHTML(int port) {
            long timestamp = System.currentTimeMillis();
            return "<!DOCTYPE html>" +
                    "<html lang=\"en\">" +
                    "<head>" +
                    "    <meta charset=\"UTF-8\">" +
                    "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                    "    <title>Smart City Management System - v" + timestamp + "</title>" +
                    "    <!-- Google Maps disabled for now -->" +
                    "    <style>" +
                    "        * { margin: 0; padding: 0; box-sizing: border-box; }" +
                    "        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; }" +
                    "        .container { max-width: 1200px; margin: 0 auto; padding: 20px; }" +
                    "        .header { text-align: center; margin-bottom: 40px; }" +
                    "        .header h1 { color: white; font-size: 2.5rem; font-weight: bold; text-shadow: 2px 2px 4px rgba(0,0,0,0.3); }" +
                    "        .modules-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 30px; margin-bottom: 40px; }" +
                    "        .module-card { background: white; border-radius: 15px; padding: 30px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); transition: transform 0.3s ease, box-shadow 0.3s ease; cursor: pointer; }" +
                    "        .module-card:hover { transform: translateY(-5px); box-shadow: 0 15px 40px rgba(0,0,0,0.3); }" +
                    "        .module-card.traffic { border-left: 5px solid #ff6b6b; }" +
                    "        .module-card.waste { border-left: 5px solid #4ecdc4; }" +
                    "        .module-card.emergency { border-left: 5px solid #45b7d1; }" +
                    "        .module-icon { font-size: 3rem; text-align: center; margin-bottom: 20px; }" +
                    "        .module-title { font-size: 1.8rem; font-weight: bold; text-align: center; margin-bottom: 15px; color: #333; }" +
                    "        .module-description { color: #666; text-align: center; line-height: 1.6; }" +
                    "        .module-content { display: none; margin-top: 20px; padding: 20px; background: #f8f9fa; border-radius: 10px; }" +
                    "        .module-content.active { display: block; }" +
                    "        .status-bar { background: rgba(255,255,255,0.9); padding: 15px; border-radius: 10px; margin-top: 20px; }" +
                    "        .status-item { display: inline-block; margin-right: 20px; padding: 8px 15px; background: #e9ecef; border-radius: 20px; font-size: 0.9rem; }" +
                    "        .btn { background: #007bff; color: white; border: none; padding: 10px 20px; border-radius: 5px; cursor: pointer; margin: 5px; transition: background 0.3s; }" +
                    "        .btn:hover { background: #0056b3; }" +
                    "        .btn-success { background: #28a745; }" +
                    "        .btn-success:hover { background: #1e7e34; }" +
                    "        .btn-warning { background: #ffc107; color: #212529; }" +
                    "        .btn-warning:hover { background: #e0a800; }" +
                    "        .btn-danger { background: #dc3545; }" +
                    "        .btn-danger:hover { background: #c82333; }" +
                    "        .data-display { background: white; padding: 20px; border-radius: 10px; margin: 10px 0; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }" +
                    "        .chart-container { height: 200px; background: #f8f9fa; border-radius: 10px; display: flex; align-items: center; justify-content: center; color: #666; }" +
                    "        .map-container { height: 300px; width: 100%; border-radius: 10px; margin: 10px 0; }" +
                    "        .map-modal { display: none; position: fixed; z-index: 1000; left: 0; top: 0; width: 100%; height: 100%; background-color: rgba(0,0,0,0.8); }" +
                    "        .map-modal-content { background-color: white; margin: 5% auto; padding: 20px; border-radius: 10px; width: 90%; height: 80%; position: relative; }" +
                    "        .close-map { color: #aaa; float: right; font-size: 28px; font-weight: bold; cursor: pointer; }" +
                    "        .close-map:hover { color: black; }" +
                    "    </style>" +
                    "</head>" +
                    "<body>" +
                    "    <div class=\"container\">" +
                    "        <div class=\"header\">" +
                    "            <h1>Welcome to Smart City System</h1>" +
                    "        </div>" +
                    "        " +
                    "        <div class=\"modules-grid\">" +
                    "            <div class=\"module-card traffic\" onclick=\"showModule('traffic')\">" +
                    "                <div class=\"module-icon\">🚦</div>" +
                    "                <div class=\"module-title\">Traffic Management</div>" +
                    "                <div class=\"module-description\">Monitor traffic flow, optimize signals, and manage congestion in real-time</div>" +
                    "                <div class=\"module-content\" id=\"traffic-content\">" +
                    "                    <div class=\"data-display\">" +
                    "                        <h3>Current Traffic Status</h3>" +
                    "                        <p>🟢 Main Street: Light Traffic</p>" +
                    "                        <p>🟡 Highway 101: Moderate Traffic</p>" +
                    "                        <p>🔴 Downtown: Heavy Traffic</p>" +
                    "                        <button class=\"btn btn-success\" onclick=\"optimizeTraffic()\">Optimize Signals</button>" +
                    "                        <button class=\"btn btn-warning\" onclick=\"viewTrafficMap()\">View Map</button>" +
                    "                    </div>" +
                    "                    <div class=\"chart-container\">Traffic Flow Chart</div>" +
                    "                </div>" +
                    "            </div>" +
                    "            " +
                    "            <div class=\"module-card waste\" onclick=\"showModule('waste')\">" +
                    "                <div class=\"module-icon\">🗑️</div>" +
                    "                <div class=\"module-title\">Waste Management</div>" +
                    "                <div class=\"module-description\">Track smart bins, schedule pickups, and optimize waste collection routes</div>" +
                    "                <div class=\"module-content\" id=\"waste-content\">" +
                    "                    <div class=\"data-display\">" +
                    "                        <h3>Smart Bin Status</h3>" +
                    "                        <p>🟢 Bin A-001: 25% Full</p>" +
                    "                        <p>🟡 Bin B-002: 75% Full</p>" +
                    "                        <p>🔴 Bin C-003: 95% Full - Pickup Needed</p>" +
                    "                        <button class=\"btn btn-success\" onclick=\"schedulePickup()\">Schedule Pickup</button>" +
                    "                        <button class=\"btn btn-warning\" onclick=\"viewBinMap()\">View Bin Map</button>" +
                    "                    </div>" +
                    "                    <div class=\"chart-container\">Waste Collection Chart</div>" +
                    "                </div>" +
                    "            </div>" +
                    "            " +
                    "            <div class=\"module-card emergency\" onclick=\"showModule('emergency')\">" +
                    "                <div class=\"module-icon\">🚨</div>" +
                    "                <div class=\"module-title\">Emergency Services</div>" +
                    "                <div class=\"module-description\">Coordinate emergency responses, dispatch services, and monitor critical situations</div>" +
                    "                <div class=\"module-content\" id=\"emergency-content\">" +
                    "                    <div class=\"data-display\">" +
                    "                        <h3>Emergency Status</h3>" +
                    "                        <p>🟢 All Systems Normal</p>" +
                    "                        <p>📞 Active Calls: 3</p>" +
                    "                        <p>🚑 Available Units: 8</p>" +
                    "                        <button class=\"btn btn-danger\" onclick=\"createEmergency()\">Create Emergency</button>" +
                    "                        <button class=\"btn btn-warning\" onclick=\"viewEmergencyMap()\">View Map</button>" +
                    "                    </div>" +
                    "                    <div class=\"chart-container\">Emergency Response Chart</div>" +
                    "                </div>" +
                    "            </div>" +
                    "        </div>" +
                    "        " +
                    "        <div class=\"status-bar\">" +
                    "            <div class=\"status-item\">🌐 Server: Running on port " + port + "</div>" +
                    "            <div class=\"status-item\">🗄️ Database: Connected</div>" +
                    "            <div class=\"status-item\">📊 Last Update: " + new java.util.Date().toString() + "</div>" +
                    "        </div>" +
                    "    </div>" +
                    "    " +
                    "    <!-- Map Modal -->" +
                    "    <div id=\"mapModal\" class=\"map-modal\">" +
                    "        <div class=\"map-modal-content\">" +
                    "            <span class=\"close-map\" onclick=\"closeMap()\">&times;</span>" +
                    "            <h2 id=\"mapTitle\">Smart City Map</h2>" +
                    "            <div id=\"map\" class=\"map-container\"></div>" +
                    "        </div>" +
                    "    </div>" +
                    "    " +
                    "    <script>" +
                    "        console.log('=== Smart City System JavaScript Loaded v" + timestamp + " ===');" +
                    "        " +
                    "        function showModule(moduleName) {" +
                    "            console.log('Showing module:', moduleName);" +
                    "            var contents = document.querySelectorAll('.module-content');" +
                    "            for (var i = 0; i < contents.length; i++) {" +
                    "                contents[i].classList.remove('active');" +
                    "            }" +
                    "            var content = document.getElementById(moduleName + '-content');" +
                    "            if (content) {" +
                    "                content.classList.add('active');" +
                    "                loadModuleData(moduleName);" +
                    "            }" +
                    "        }" +
                    "        " +
                    "        function loadModuleData(moduleName) {" +
                    "            fetch('/api/' + moduleName)" +
                    "                .then(function(response) { return response.json(); })" +
                    "                .then(function(data) { updateModuleDisplay(moduleName, data); })" +
                    "                .catch(function(error) { console.error('Error loading data:', error); });" +
                    "        }" +
                    "        " +
                    "        function updateModuleDisplay(moduleName, data) {" +
                    "            var content = document.getElementById(moduleName + '-content');" +
                    "            if (!content) return;" +
                    "            console.log('Data received for', moduleName, ':', data);" +
                    "            " +
                    "            if (moduleName === 'traffic') {" +
                    "                var html = '<div class=\"data-display\"><h3>Traffic Data</h3>';" +
                    "                if (data.locations) {" +
                    "                    for (var location in data.locations) {" +
                    "                        var info = data.locations[location];" +
                    "                        html += '<p>' + location + ': ' + info.trafficLevel + ' traffic</p>';" +
                    "                    }" +
                    "                }" +
                    "                html += '</div>';" +
                    "                content.innerHTML = html;" +
                    "            } else if (moduleName === 'waste') {" +
                    "                var html = '<div class=\"data-display\"><h3>Waste Data</h3>';" +
                    "                if (data.bins) {" +
                    "                    for (var binId in data.bins) {" +
                    "                        var info = data.bins[binId];" +
                    "                        html += '<p>' + binId + ': ' + info.fillLevel + '% full</p>';" +
                    "                    }" +
                    "                }" +
                    "                html += '</div>';" +
                    "                content.innerHTML = html;" +
                    "            } else if (moduleName === 'emergency') {" +
                    "                var html = '<div class=\"data-display\"><h3>Emergency Data</h3>';" +
                    "                html += '<p>Active Calls: ' + data.activeCalls + '</p>';" +
                    "                html += '<p>Available Units: ' + data.availableUnits + '</p>';" +
                    "                html += '</div>';" +
                    "                content.innerHTML = html;" +
                    "            }" +
                    "        }" +
                    "    </script>" +
                    "</body>" +
                    "</html>";
        }
    }

    static class InfoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            JSONObject obj = new JSONObject();
            obj.put("city", "Smartville");
            obj.put("population", 500000);
            obj.put("status", "ok");

            byte[] bytes = obj.toString(2).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
    
    static class TrafficHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            JSONObject obj = new JSONObject();
            obj.put("status", "active");
            obj.put("lastUpdate", new java.util.Date().toString());
            
            JSONObject locations = new JSONObject();
            
            // Fetch data from database
            try (java.sql.Connection conn = MySqlDatabase.connect(
                    Env.get("MYSQL_HOST", "localhost"),
                    Env.get("MYSQL_PORT", "3306"),
                    Env.get("MYSQL_DB", "smartcity"),
                    Env.get("MYSQL_USER", "root"),
                    Env.get("MYSQL_PASSWORD", ""))) {
                
                if (conn != null) {
                    // Get latest traffic data for each location
                    String sql = "SELECT location, traffic_level, vehicle_count, avg_speed, signal_status, timestamp " +
                                 "FROM traffic_data " +
                                 "WHERE (location, timestamp) IN " +
                                 "(SELECT location, MAX(timestamp) FROM traffic_data GROUP BY location)";
                    
                    try (java.sql.Statement stmt = conn.createStatement();
                         java.sql.ResultSet rs = stmt.executeQuery(sql)) {
                        
                        while (rs.next()) {
                            String location = rs.getString("location");
                            JSONObject locationData = new JSONObject();
                            locationData.put("trafficLevel", rs.getString("traffic_level"));
                            locationData.put("vehicleCount", rs.getInt("vehicle_count"));
                            locationData.put("avgSpeed", rs.getDouble("avg_speed"));
                            locationData.put("signalStatus", rs.getString("signal_status"));
                            locations.put(location, locationData);
                        }
                    }
                }
            } catch (java.sql.SQLException e) {
                System.err.println("Database error in TrafficHandler: " + e.getMessage());
                obj.put("error", "Database connection failed");
            }
            
            obj.put("locations", locations);

            byte[] bytes = obj.toString(2).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    static class WasteHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            WasteMonitor monitor = WasteMonitor.getInstance();
            Map<String, WasteMonitor.BinData> binData = monitor.getCurrentBinStatus();
            List<WasteMonitor.BinData> needsPickup = monitor.getBinsNeedingPickup();
            
            JSONObject obj = new JSONObject();
            obj.put("status", "monitoring");
            obj.put("lastUpdate", new java.util.Date().toString());
            
            JSONObject bins = new JSONObject();
            for (Map.Entry<String, WasteMonitor.BinData> entry : binData.entrySet()) {
                WasteMonitor.BinData data = entry.getValue();
                JSONObject binDataJson = new JSONObject();
                binDataJson.put("location", data.location);
                binDataJson.put("fillLevel", data.fillLevel);
                binDataJson.put("status", data.status);
                bins.put(data.binId, binDataJson);
            }
            obj.put("bins", bins);
            
            JSONArray pickupNeeded = new JSONArray();
            for (WasteMonitor.BinData bin : needsPickup) {
                JSONObject pickupBin = new JSONObject();
                pickupBin.put("binId", bin.binId);
                pickupBin.put("location", bin.location);
                pickupBin.put("fillLevel", bin.fillLevel);
                pickupNeeded.put(pickupBin);
            }
            obj.put("pickupNeeded", pickupNeeded);

            byte[] bytes = obj.toString(2).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    static class EmergencyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            JSONObject obj = new JSONObject();
            obj.put("status", "operational");
            obj.put("lastUpdate", new java.util.Date().toString());
            
            JSONArray calls = new JSONArray();
            JSONArray units = new JSONArray();
            int activeCallsCount = 0;
            int availableUnitsCount = 0;
            
            // Fetch data from database
            try (java.sql.Connection conn = MySqlDatabase.connect(
                    Env.get("MYSQL_HOST", "localhost"),
                    Env.get("MYSQL_PORT", "3306"),
                    Env.get("MYSQL_DB", "smartcity"),
                    Env.get("MYSQL_USER", "root"),
                    Env.get("MYSQL_PASSWORD", ""))) {
                
                if (conn != null) {
                    // Fetch active emergency calls
                    String callsSql = "SELECT call_id, emergency_type, location, priority, status, assigned_unit, created_at " +
                                      "FROM emergency_calls " +
                                      "WHERE status IN ('received', 'dispatched') " +
                                      "ORDER BY created_at DESC LIMIT 20";
                    
                    try (java.sql.Statement stmt = conn.createStatement();
                         java.sql.ResultSet rs = stmt.executeQuery(callsSql)) {
                        
                        while (rs.next()) {
                            JSONObject callData = new JSONObject();
                            callData.put("callId", rs.getString("call_id"));
                            callData.put("emergencyType", rs.getString("emergency_type"));
                            callData.put("location", rs.getString("location"));
                            callData.put("priority", rs.getString("priority"));
                            callData.put("status", rs.getString("status"));
                            callData.put("assignedUnit", rs.getString("assigned_unit"));
                            calls.put(callData);
                            activeCallsCount++;
                        }
                    }
                    
                    // Fetch emergency units
                    String unitsSql = "SELECT unit_id, unit_type, status, location, last_update " +
                                      "FROM emergency_units " +
                                      "ORDER BY last_update DESC";
                    
                    try (java.sql.Statement stmt = conn.createStatement();
                         java.sql.ResultSet rs = stmt.executeQuery(unitsSql)) {
                        
                        while (rs.next()) {
                            JSONObject unitData = new JSONObject();
                            unitData.put("unitId", rs.getString("unit_id"));
                            unitData.put("unitType", rs.getString("unit_type"));
                            unitData.put("status", rs.getString("status"));
                            unitData.put("location", rs.getString("location"));
                            units.put(unitData);
                            
                            if ("available".equals(rs.getString("status"))) {
                                availableUnitsCount++;
                            }
                        }
                    }
                    
                    // Calculate average response time
                    String avgResponseSql = "SELECT AVG(response_time) as avg_time FROM emergency_responses";
                    double avgResponseTime = 0.0;
                    try (java.sql.Statement stmt = conn.createStatement();
                         java.sql.ResultSet rs = stmt.executeQuery(avgResponseSql)) {
                        if (rs.next()) {
                            avgResponseTime = rs.getDouble("avg_time");
                        }
                    }
                    
                    obj.put("activeCalls", activeCallsCount);
                    obj.put("availableUnits", availableUnitsCount);
                    obj.put("avgResponseTime", String.format("%.1f minutes", avgResponseTime));
                }
            } catch (java.sql.SQLException e) {
                System.err.println("Database error in EmergencyHandler: " + e.getMessage());
                obj.put("error", "Database connection failed");
                obj.put("activeCalls", 0);
                obj.put("availableUnits", 0);
                obj.put("avgResponseTime", "0.0 minutes");
            }
            
            obj.put("calls", calls);
            obj.put("units", units);

            byte[] bytes = obj.toString(2).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}
