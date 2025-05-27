package smartcity;

import javax.swing.*;

public class WasteManagementModule extends JFrame {
    public WasteManagementModule() {
        setTitle("Waste Management");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JLabel label = new JLabel("Smart bins data shown here.");
        label.setBounds(100, 100, 200, 30);
        add(label);
        setLayout(null);
        setVisible(true);
    }
}
