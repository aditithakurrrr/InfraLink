package smartcity;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class Dashboard extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;

    public Dashboard() {
        setTitle("Smart City Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        // ==== HEADER ====
        JLabel header = new JLabel("Welcome to Smart City System", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // ==== BUTTON PANEL ====
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        buttonPanel.setBackground(new Color(230, 240, 255));

        JButton trafficButton = createStyledButton("Traffic", "resources/icons/traffic.png");
        JButton wasteButton = createStyledButton("Waste", "resources/icons/waste.png");
        JButton emergencyButton = createStyledButton("Emergency", "resources/icons/emergency.png");

        buttonPanel.add(trafficButton);
        buttonPanel.add(wasteButton);
        buttonPanel.add(emergencyButton);

        // ==== CONTENT PANEL ====
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        contentPanel.add(new TrafficPanel(), "traffic");
        contentPanel.add(new WastePanel(), "waste");
        contentPanel.add(new EmergencyPanel(), "emergency");

        // ==== BUTTON ACTIONS ====
        trafficButton.addActionListener((ActionEvent e) -> showCard("traffic", trafficButton));
        wasteButton.addActionListener((ActionEvent e) -> showCard("waste", wasteButton));
        emergencyButton.addActionListener((ActionEvent e) -> showCard("emergency", emergencyButton));

        // ==== MAIN PANEL ====
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(230, 240, 255));
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JButton createStyledButton(String text, String iconPath) {
        ImageIcon icon = new ImageIcon(iconPath);
        JButton button = new JButton(text, icon);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(100, 149, 237));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return button;
    }

    private void showCard(String name, JButton clickedButton) {
        // Animation: flash color
        Color old = clickedButton.getBackground();
        clickedButton.setBackground(new Color(65, 105, 225)); // darker blue
        Timer timer = new Timer(150, e -> clickedButton.setBackground(old));
        timer.setRepeats(false);
        timer.start();

        cardLayout.show(contentPanel, name);
    }
}
