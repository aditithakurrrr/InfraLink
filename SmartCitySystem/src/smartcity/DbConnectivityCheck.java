package smartcity;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbConnectivityCheck {
    public static void main(String[] args) throws Exception {
        String host = Env.get("MYSQL_HOST", args.length > 0 ? args[0] : "localhost");
        String port = Env.get("MYSQL_PORT", args.length > 1 ? args[1] : "3306");
        String database = Env.get("MYSQL_DB", args.length > 2 ? args[2] : "smartcity");
        String user = Env.get("MYSQL_USER", args.length > 3 ? args[3] : "root");
        String password = Env.get("MYSQL_PASSWORD", args.length > 4 ? args[4] : "");

        try (Connection conn = MySqlDatabase.connect(host, port, database, user, password)) {
            if (conn == null) {
                System.out.println("Connection failed");
                System.exit(1);
            }
            System.out.println("Connected to MySQL successfully");
            try (Statement st = conn.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS healthcheck (id INT PRIMARY KEY AUTO_INCREMENT, ts TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
                st.execute("INSERT INTO healthcheck () VALUES ()");
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS c FROM healthcheck")) {
                    if (rs.next()) {
                        System.out.println("healthcheck rows: " + rs.getInt("c"));
                    }
                }
            }
        }
    }
}

