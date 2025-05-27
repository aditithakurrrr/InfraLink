package smartcity;

import java.awt.*;
import javax.swing.*;

public class EmergencyPanel extends JPanel {
    public EmergencyPanel() {
        setLayout(new BorderLayout());
        JLabel label = new JLabel("🚨 Emergency service interface", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        add(label, BorderLayout.CENTER);
    }
}
