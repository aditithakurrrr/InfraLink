package smartcity;

import java.sql.*;

public class Database {
    public static Connection connect() {
        try {
            String url = "jdbc:sqlite:database/smartcity.db";
            return DriverManager.getConnection(url);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
