package com.vehiclerental;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterPanel extends JPanel {
    private JFrame parentFrame;

    public RegisterPanel(JFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 248, 255));
        initComponents();
    }

    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Register User", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblTitle, gbc);

        JLabel lblEmail = new JLabel("Email:");
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        add(lblEmail, gbc);

        JTextField tfEmail = new JTextField(20);
        gbc.gridx = 1;
        add(tfEmail, gbc);

        JLabel lblPassword = new JLabel("Password:");
        gbc.gridx = 0; gbc.gridy = 2;
        add(lblPassword, gbc);

        JPasswordField pfPassword = new JPasswordField(20);
        gbc.gridx = 1;
        add(pfPassword, gbc);

        JButton btnRegister = new JButton("Register");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        add(btnRegister, gbc);

        btnRegister.addActionListener(e -> {
            String email = tfEmail.getText().trim();
            String password = new String(pfPassword.getPassword()).trim();
            if(email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }
            try(Connection conn = DBConnection.getConnection()) {
                String checkSql = "SELECT * FROM users WHERE email=?";
                PreparedStatement psCheck = conn.prepareStatement(checkSql);
                psCheck.setString(1, email);
                ResultSet rs = psCheck.executeQuery();
                if(rs.next()) {
                    JOptionPane.showMessageDialog(this, "Email already exists.");
                    return;
                }
                String insertSql = "INSERT INTO users (email, password) VALUES (?, ?)";
                PreparedStatement psInsert = conn.prepareStatement(insertSql);
                psInsert.setString(1, email);
                psInsert.setString(2, password);
                psInsert.executeUpdate();
                JOptionPane.showMessageDialog(this, "Registration successful!");
                parentFrame.setContentPane(new LoginPanel(parentFrame));
                parentFrame.revalidate();
                parentFrame.repaint();
            } catch(SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        });
    }
}

