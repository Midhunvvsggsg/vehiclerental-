package com.vehiclerental;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;

public class HomePanel extends JPanel {
    private JFrame parentFrame;
    private String userEmail;

    public HomePanel(JFrame frame, String email) {
        this.parentFrame = frame;
        this.userEmail = email;
        initComponents();
    }

    private void initComponents() {
        removeAll();
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255));

        // Welcome Label
        JLabel lblWelcome = new JLabel("Welcome, " + userEmail, SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(lblWelcome, BorderLayout.NORTH);

        // Center Panel for Buttons
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(240, 248, 255));

        JButton btnRegisterVehicle = new JButton("Register Vehicle");
        JButton btnRentVehicle = new JButton("Rent Vehicle");
        JButton btnReturnVehicle = new JButton("Return Vehicle");
        JButton btnLogout = new JButton("Logout");

        // Style & add buttons
        for (JButton b : new JButton[]{btnRegisterVehicle, btnRentVehicle, btnReturnVehicle, btnLogout}) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(250, 50));
            b.setBackground(new Color(70, 130, 180));
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            b.setFont(new Font("Segoe UI", Font.BOLD, 16));
            centerPanel.add(b);
            centerPanel.add(Box.createVerticalStrut(20));
        }

        add(centerPanel, BorderLayout.CENTER);

        // Button Actions
        btnLogout.addActionListener(e -> {
            parentFrame.setContentPane(new LoginPanel(parentFrame));
            parentFrame.revalidate();
            parentFrame.repaint();
        });

        btnRegisterVehicle.addActionListener(e -> registerVehicle());
        btnRentVehicle.addActionListener(e -> showAvailableVehicles());
        btnReturnVehicle.addActionListener(e -> returnVehicle());
    }

    private void registerVehicle() {
        JTextField tfModel = new JTextField();
        JTextField tfBrand = new JTextField();
        JTextField tfRent = new JTextField();

        Object[] message = {"Model:", tfModel, "Brand:", tfBrand, "Rent per Day:", tfRent};
        int option = JOptionPane.showConfirmDialog(this, message, "Register Vehicle", JOptionPane.OK_CANCEL_OPTION);
        if(option != JOptionPane.OK_OPTION) return;

        String model = tfModel.getText().trim();
        String brand = tfBrand.getText().trim();
        String rentStr = tfRent.getText().trim();
        if(model.isEmpty() || brand.isEmpty() || rentStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Vehicle Photo");
        int fileOption = chooser.showOpenDialog(this);
        if(fileOption != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try(Connection conn = DBConnection.getConnection();
            FileInputStream fis = new FileInputStream(file)) {

            double rent = Double.parseDouble(rentStr);
            String sql = "INSERT INTO vehicles (owner_username, model, brand, rent_per_day, available, photo, active) VALUES (?,?,?,?,1,?,1)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, userEmail);
            ps.setString(2, model);
            ps.setString(3, brand);
            ps.setDouble(4, rent);
            ps.setBinaryStream(5, fis, (int) file.length());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Vehicle registered successfully!");

        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void showAvailableVehicles() {
        removeAll();
        setLayout(new BorderLayout());

        JPanel vehiclePanel = new JPanel();
        vehiclePanel.setLayout(new BoxLayout(vehiclePanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(vehiclePanel);
        add(scrollPane, BorderLayout.CENTER);

        JButton btnBack = new JButton("Back");
        btnBack.setBackground(new Color(70,130,180));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setFont(new Font("Segoe UI",Font.BOLD,14));
        btnBack.addActionListener(e -> {
            initComponents();
            revalidate();
            repaint();
        });
        JPanel southPanel = new JPanel();
        southPanel.add(btnBack);
        add(southPanel, BorderLayout.SOUTH);

        try(Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM vehicles WHERE available=1 AND active=1";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while(rs.next()) {
                int vehicleId = rs.getInt("id");
                String brandModel = rs.getString("brand")+" "+rs.getString("model");
                double rentPerDay = rs.getDouble("rent_per_day");
                byte[] imgBytes = rs.getBytes("photo");

                JPanel card = new JPanel();
                card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));
                card.setBackground(Color.WHITE);
                card.setMaximumSize(new Dimension(700, 100));

                // Photo small on left
                JLabel lblImg;
                if(imgBytes!=null) {
                    ImageIcon icon = new ImageIcon(imgBytes);
                    Image img = icon.getImage().getScaledInstance(100, 70, Image.SCALE_SMOOTH);
                    lblImg = new JLabel(new ImageIcon(img));
                } else {
                    lblImg = new JLabel("No Image");
                    lblImg.setPreferredSize(new Dimension(100, 70));
                }
                card.add(Box.createHorizontalStrut(10));
                card.add(lblImg);
                card.add(Box.createHorizontalStrut(10));

                // Vehicle Details
                JPanel details = new JPanel();
                details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
                details.setBackground(Color.WHITE);
                details.add(new JLabel(brandModel));
                details.add(new JLabel("₹"+rentPerDay+"/day"));

                JButton btnRent = new JButton("Rent");
                btnRent.setBackground(new Color(46,139,87));
                btnRent.setForeground(Color.WHITE);
                btnRent.addActionListener(ev -> rentVehicle(vehicleId));

                details.add(Box.createVerticalStrut(5));
                details.add(btnRent);
                card.add(details);

                vehiclePanel.add(card);
                vehiclePanel.add(Box.createVerticalStrut(10));
            }

        } catch(SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching vehicles: " + ex.getMessage());
        }

        revalidate();
        repaint();
    }

    private void rentVehicle(int vehicleId) {
        String daysStr = JOptionPane.showInputDialog(this, "Number of days to rent:");
        if(daysStr == null || daysStr.isEmpty()) return;

        int days;
        try {
            days = Integer.parseInt(daysStr);
            if(days <= 0) throw new NumberFormatException();
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid number of days!");
            return;
        }

        try(Connection conn = DBConnection.getConnection()) {
            String sqlVehicle = "SELECT rent_per_day FROM vehicles WHERE id=? AND available=1 AND active=1";
            PreparedStatement psVehicle = conn.prepareStatement(sqlVehicle);
            psVehicle.setInt(1, vehicleId);
            ResultSet rsVehicle = psVehicle.executeQuery();

            if(rsVehicle.next()) {
                double rentPerDay = rsVehicle.getDouble("rent_per_day");
                double totalCost = rentPerDay * days;

                String sqlInsert = "INSERT INTO rentals (username, vehicle_id, start_date, end_date, total_cost, returned) VALUES (?, ?, ?, ?, ?, 0)";
                PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
                psInsert.setString(1, userEmail);
                psInsert.setInt(2, vehicleId);
                psInsert.setDate(3, java.sql.Date.valueOf(LocalDate.now()));
                psInsert.setDate(4, java.sql.Date.valueOf(LocalDate.now().plusDays(days)));
                psInsert.setDouble(5, totalCost);
                psInsert.executeUpdate();

                String sqlUpdate = "UPDATE vehicles SET available=0 WHERE id=?";
                PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
                psUpdate.setInt(1, vehicleId);
                psUpdate.executeUpdate();

                JOptionPane.showMessageDialog(this, "Vehicle rented for " + days + " day(s)! Total cost: ₹" + totalCost);
                showAvailableVehicles(); // refresh list to remove rented vehicle

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Vehicle ID.");
            }

        } catch(SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during renting: " + ex.getMessage());
        }
    }

    private void returnVehicle() {
        removeAll();
        setLayout(new BorderLayout());

        // Panel for rentals
        JPanel rentalPanel = new JPanel();
        rentalPanel.setLayout(new BoxLayout(rentalPanel, BoxLayout.Y_AXIS));
        rentalPanel.setBackground(new Color(240, 248, 255));

        JScrollPane scrollPane = new JScrollPane(rentalPanel);
        add(scrollPane, BorderLayout.CENTER);

        // Back button
        JButton btnBack = new JButton("Back");
        btnBack.setBackground(new Color(70, 130, 180));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Fixed back action
        btnBack.addActionListener(e -> {
            parentFrame.setContentPane(new HomePanel(parentFrame, userEmail)); // reload HomePanel
            parentFrame.revalidate();
            parentFrame.repaint();
        });

        JPanel southPanel = new JPanel();
        southPanel.add(btnBack);
        add(southPanel, BorderLayout.SOUTH);

        try(Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT r.id, v.brand, v.model, v.photo, r.start_date, r.end_date FROM rentals r JOIN vehicles v ON r.vehicle_id=v.id WHERE r.username=? AND r.returned=0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, userEmail);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                int rentalId = rs.getInt("id");
                String brandModel = rs.getString("brand") + " " + rs.getString("model");
                Date start = rs.getDate("start_date");
                Date end = rs.getDate("end_date");
                long days = (end.getTime() - start.getTime()) / (1000*60*60*24);
                byte[] imgBytes = rs.getBytes("photo");

                JPanel card = new JPanel();
                card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));
                card.setBackground(Color.WHITE);
                card.setMaximumSize(new Dimension(700,100));

                // Photo small
                JLabel lblImg;
                if(imgBytes!=null) {
                    ImageIcon icon = new ImageIcon(imgBytes);
                    Image img = icon.getImage().getScaledInstance(100, 70, Image.SCALE_SMOOTH);
                    lblImg = new JLabel(new ImageIcon(img));
                } else {
                    lblImg = new JLabel("No Image");
                    lblImg.setPreferredSize(new Dimension(100, 70));
                }
                card.add(Box.createHorizontalStrut(10));
                card.add(lblImg);
                card.add(Box.createHorizontalStrut(10));

                JPanel details = new JPanel();
                details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
                details.setBackground(Color.WHITE);
                details.add(new JLabel(brandModel + " | Days rented: " + days));

                JButton btnReturn = new JButton("Return");
                btnReturn.setBackground(new Color(178,34,34));
                btnReturn.setForeground(Color.WHITE);
                btnReturn.addActionListener(ev -> processReturn(rentalId));

                details.add(Box.createVerticalStrut(5));
                details.add(btnReturn);
                card.add(details);

                rentalPanel.add(card);
                rentalPanel.add(Box.createVerticalStrut(10));
            }

        } catch(SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching rentals: " + ex.getMessage());
        }

        revalidate();
        repaint();
    }

    private void processReturn(int rentalId) {
        try(Connection conn = DBConnection.getConnection()) {
            String sqlGetVehicle = "SELECT vehicle_id FROM rentals WHERE id=?";
            PreparedStatement psGetVehicle = conn.prepareStatement(sqlGetVehicle);
            psGetVehicle.setInt(1, rentalId);
            ResultSet rs = psGetVehicle.executeQuery();
            int vehicleId = -1;
            if(rs.next()) {
                vehicleId = rs.getInt("vehicle_id");
            }

            // Mark rental returned
            String sqlUpdateRental = "UPDATE rentals SET returned=1 WHERE id=?";
            PreparedStatement psUpdateRental = conn.prepareStatement(sqlUpdateRental);
            psUpdateRental.setInt(1, rentalId);
            psUpdateRental.executeUpdate();

            // Make vehicle inactive permanently
            if(vehicleId != -1) {
                String sqlUpdateVehicle = "UPDATE vehicles SET available=1, active=0 WHERE id=?";
                PreparedStatement psUpdateVehicle = conn.prepareStatement(sqlUpdateVehicle);
                psUpdateVehicle.setInt(1, vehicleId);
                psUpdateVehicle.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Vehicle returned successfully!");
            returnVehicle(); // Refresh return panel

        } catch(SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during return: " + ex.getMessage());
        }
    }
}


