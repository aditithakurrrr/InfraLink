package smartcity;

import java.sql.*;
import javax.swing.*;

public class Login extends JFrame {
    JTextField userField;
    JPasswordField passField;

    public Login() {
        setTitle("Login");
        setSize(300, 200);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");
        userField = new JTextField();
        passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");

        userLabel.setBounds(30, 30, 80, 25);
        userField.setBounds(120, 30, 120, 25);
        passLabel.setBounds(30, 70, 80, 25);
        passField.setBounds(120, 70, 120, 25);
        loginBtn.setBounds(100, 110, 80, 30);

        add(userLabel);
        add(userField);
        add(passLabel);
        add(passField);
        add(loginBtn);

        loginBtn.addActionListener(e -> validateLogin());

        setVisible(true);
    }

    private void validateLogin() {
        String user = userField.getText();
        String pass = String.valueOf(passField.getPassword());

        try (Connection con = Database.connect()) {
            String query = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, user);
            pst.setString(2, pass);

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                dispose();
                new Dashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
