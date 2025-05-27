package smartcity;

import java.awt.*;
import javax.swing.*;

public class TrafficPanel extends JPanel {
    public TrafficPanel() {
        setLayout(new BorderLayout());
        JLabel label = new JLabel("🚦 Traffic data will be monitored here", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        add(label, BorderLayout.CENTER);
    }
}
