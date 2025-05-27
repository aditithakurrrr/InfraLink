package smartcity;

import javax.swing.*;

public class EmergencyModule extends JFrame {
    public EmergencyModule() {
        setTitle("Emergency Services");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JLabel label = new JLabel("Emergency services interface.");
        label.setBounds(100, 100, 200, 30);
        add(label);
        setLayout(null);
        setVisible(true);
    }
}
