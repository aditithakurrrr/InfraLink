package smartcity;

import javax.swing.*;
import org.json.JSONObject;  // Import org.json library

public class Main {
    public static void main(String[] args) {
        
        // Example JSON usage
        JSONObject obj = new JSONObject();
        obj.put("city", "Smartville");
        obj.put("population", 500000);
        
        System.out.println("Smart City JSON Info:");
        System.out.println(obj.toString(4));  // Pretty print with 4-space indent

        // Start the Swing GUI
        SwingUtilities.invokeLater(() -> {
            new Dashboard();
        });
    }
}
