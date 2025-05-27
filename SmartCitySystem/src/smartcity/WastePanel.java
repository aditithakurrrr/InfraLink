package smartcity;

import java.awt.*;
import javax.swing.*;

public class WastePanel extends JPanel {
    public WastePanel() {
        setLayout(new BorderLayout());
        JLabel label = new JLabel("🗑️ Smart bins data will be shown here", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        add(label, BorderLayout.CENTER);
    }
}
