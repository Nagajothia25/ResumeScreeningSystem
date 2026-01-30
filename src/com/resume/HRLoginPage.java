package com.resume;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class HRLoginPage extends JFrame implements ActionListener {
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginBtn = new JButton("Login");
    private final JButton backBtn = new JButton("Back");

    public HRLoginPage() {
        setTitle("HR Login - Resume Screening System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Header ---
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel title = new JLabel("HR Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(45, 95, 200));
        headerPanel.add(title);

        add(headerPanel, BorderLayout.NORTH);

        // --- Main Panel ---
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 248, 252));
        mainPanel.setBorder(new EmptyBorder(60, 80, 60, 80));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(40, 60, 40, 60));
        card.setPreferredSize(new Dimension(400, 350));

        JLabel loginLabel = new JLabel("Welcome, HR");
        loginLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        loginLabel.setForeground(new Color(50, 50, 50));
        loginLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Login to manage candidate resumes");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subLabel.setForeground(new Color(90, 90, 90));
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(loginLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(subLabel);
        card.add(Box.createVerticalStrut(30));

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 15);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(fieldFont);
        card.add(emailLabel);
        card.add(emailField);
        card.add(Box.createVerticalStrut(10));

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(fieldFont);
        card.add(passLabel);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(20));
        
     // Buttons
        Color blue = new Color(41, 128, 185);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 15);

        loginBtn.setBackground(blue);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(btnFont);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        backBtn.setBackground(new Color(52, 73, 94));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(btnFont);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(39, 174, 96));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(btnFont);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);
        card.add(btnPanel);

        registerBtn.addActionListener(this);
        loginBtn.addActionListener(this);
        backBtn.addActionListener(this);

        mainPanel.add(card);
        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == loginBtn) {
            try (Connection conn = DBConnection.getConnection()) {
                String sql = "SELECT * FROM HR_USERS WHERE EMAIL=? AND PASSWORD=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, emailField.getText());
                ps.setString(2, new String(passwordField.getPassword()));
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String email = rs.getString("EMAIL");
                    new HRDashboard(emailField.getText());
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        } else if (src == backBtn) {
            new RoleSelectionPage().setVisible(true);
            dispose();
        } else if (((JButton) src).getText().equals("Register")) {
            new HRRegister().setVisible(true); // <-- this opens your register page
            dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HRLoginPage::new);
    }
}
