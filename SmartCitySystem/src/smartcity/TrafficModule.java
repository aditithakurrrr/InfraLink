package smartcity;

import javax.swing.*;

public class TrafficModule extends JFrame {
    public TrafficModule() {
        setTitle("Traffic Management");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JLabel label = new JLabel("Traffic data monitored here.");
        label.setBounds(100, 100, 200, 30);
        add(label);
        setLayout(null);
        setVisible(true);
    }
}
