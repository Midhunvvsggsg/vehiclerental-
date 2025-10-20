package com.vehiclerental;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPanel extends JPanel {
    private JFrame parentFrame;
    private JTextField tfEmail;
    private JPasswordField pfPassword;

    public LoginPanel(JFrame frame) {
        this.parentFrame = frame;
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 248, 255));
        initComponents();
    }

    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Vehicle Rental System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblTitle, gbc);

        JLabel lblEmail = new JLabel("Email:");
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        add(lblEmail, gbc);

        tfEmail = new JTextField(20);
        gbc.gridx = 1;
        add(tfEmail, gbc);

        JLabel lblPassword = new JLabel("Password:");
        gbc.gridx = 0; gbc.gridy = 2;
        add(lblPassword, gbc);

        pfPassword = new JPasswordField(20);
        gbc.gridx = 1;
        add(pfPassword, gbc);

        JButton btnLogin = new JButton("Login");
        gbc.gridx = 0; gbc.gridy = 3;
        add(btnLogin, gbc);

        JButton btnRegister = new JButton("Register");
        gbc.gridx = 1;
        add(btnRegister, gbc);

        btnLogin.addActionListener(e -> loginUser());
        btnRegister.addActionListener(e -> {
            parentFrame.setContentPane(new RegisterPanel(parentFrame));
            parentFrame.revalidate();
            parentFrame.repaint();
        });
    }

    private void loginUser() {
        String email = tfEmail.getText().trim();
        String password = new String(pfPassword.getPassword()).trim();
        if(email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }
        try(Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                parentFrame.setContentPane(new HomePanel(parentFrame, email));
                parentFrame.revalidate();
                parentFrame.repaint();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password.");
            }
        } catch(SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
}

