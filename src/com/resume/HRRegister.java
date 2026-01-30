package com.resume;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class HRRegister extends JFrame {

    private JTextField nameField, emailField;
    private JPasswordField passwordField;

    public HRRegister() {
        setTitle("HR Registration");
        setSize(400, 370);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Background panel
        JPanel bgPanel = new JPanel();
        bgPanel.setBackground(new Color(30, 60, 150));
        bgPanel.setLayout(new GridBagLayout());

        // Card panel (white form)
        JPanel cardPanel = new JPanel();
        cardPanel.setPreferredSize(new Dimension(300, 300));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setLayout(null);

        JLabel title = new JLabel("HR REGISTER", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBounds(0, 10, 300, 30);
        cardPanel.add(title);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(30, 60, 80, 25);
        cardPanel.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(110, 60, 150, 25);
        cardPanel.add(nameField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(30, 100, 80, 25);
        cardPanel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(110, 100, 150, 25);
        cardPanel.add(emailField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 140, 80, 25);
        cardPanel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(110, 140, 150, 25);
        cardPanel.add(passwordField);

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(100, 190, 100, 30);
        registerButton.setBackground(new Color(30, 60, 150));
        registerButton.setForeground(Color.WHITE);
        cardPanel.add(registerButton);

        JButton backButton = new JButton("Back");
        backButton.setBounds(100, 235, 100, 30);
        backButton.setBackground(new Color(0, 150, 200));
        backButton.setForeground(Color.WHITE);
        cardPanel.add(backButton);

        bgPanel.add(cardPanel);
        add(bgPanel);

        // Action listeners
        registerButton.addActionListener(e -> registerHR());
        backButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Back button clicked!");
            dispose();
        });
    }

    private void registerHR() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO HR_USERS (NAME, EMAIL, PASSWORD) VALUES (?, ?, ?)"
            );
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registration successful!");
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        catch (ClassNotFoundException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database driver not found!");
            }

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HRRegister().setVisible(true));
    }
}
