package com.resume;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EditProfilePage extends JFrame implements ActionListener {

    private final JTextField qualificationField = new JTextField();
    private final JTextField experienceField = new JTextField();
    private final JTextField skillsField = new JTextField();
    private final JButton saveBtn = new JButton("Save Changes");
    private final JButton backBtn = new JButton("Back");
    private final String email;

    public EditProfilePage(String email) {
        this.email = email;

        // 🩵 Frame setup
        setTitle("Edit Profile");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));

        // 🩵 Title
        JLabel titleLabel = new JLabel("Edit Your Profile", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(30, 60, 114));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // 🩵 Center Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel qualificationLabel = new JLabel("Qualification:");
        JLabel experienceLabel = new JLabel("Experience:");
        JLabel skillsLabel = new JLabel("Skills:");

        qualificationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        experienceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        skillsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        qualificationField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        experienceField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        skillsField.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        qualificationField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        experienceField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        skillsField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        // Layout arrangement
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(qualificationLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(qualificationField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(experienceLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(experienceField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(skillsLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 2; formPanel.add(skillsField, gbc);

        add(formPanel, BorderLayout.CENTER);

        // 🩵 Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setBackground(Color.WHITE);

        styleButton(saveBtn, new Color(30, 60, 114), Color.WHITE);
        styleButton(backBtn, Color.WHITE, new Color(30, 60, 114));
        backBtn.setBorder(BorderFactory.createLineBorder(new Color(30, 60, 114)));

        buttonPanel.add(saveBtn);
        buttonPanel.add(backBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Action Listeners
        saveBtn.addActionListener(this);
        backBtn.addActionListener(this);

        // Load data
        loadCurrent();

        setVisible(true);
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setOpaque(true);
    }

    private void loadCurrent() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT QUALIFICATION, EXPERIENCE, SKILLS FROM CANDIDATE_PROFILES p JOIN CANDIDATE_USERS u ON p.CANDIDATE_ID=u.CANDIDATE_ID WHERE u.EMAIL=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        qualificationField.setText(rs.getString("QUALIFICATION"));
                        experienceField.setText(rs.getString("EXPERIENCE"));
                        skillsField.setText(rs.getString("SKILLS"));
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveBtn) {
            try (Connection conn = DBConnection.getConnection()) {
                String upd = "UPDATE CANDIDATE_PROFILES SET QUALIFICATION=?, EXPERIENCE=?, SKILLS=? WHERE CANDIDATE_ID=(SELECT CANDIDATE_ID FROM CANDIDATE_USERS WHERE EMAIL=?)";
                try (PreparedStatement ps = conn.prepareStatement(upd)) {
                    ps.setString(1, qualificationField.getText());
                    ps.setString(2, experienceField.getText());
                    ps.setString(3, skillsField.getText());
                    ps.setString(4, email);
                    int cnt = ps.executeUpdate();

                    if (cnt == 0) {
                        String ins = "INSERT INTO CANDIDATE_PROFILES (CANDIDATE_ID, QUALIFICATION, EXPERIENCE, SKILLS) VALUES ((SELECT CANDIDATE_ID FROM CANDIDATE_USERS WHERE EMAIL=?), ?, ?, ?)";
                        try (PreparedStatement ps2 = conn.prepareStatement(ins)) {
                            ps2.setString(1, email);
                            ps2.setString(2, qualificationField.getText());
                            ps2.setString(3, experienceField.getText());
                            ps2.setString(4, skillsField.getText());
                            ps2.executeUpdate();
                        }
                    }

                    JOptionPane.showMessageDialog(this, "Profile updated successfully!");
                    new CandidateDashboard(email);
                    dispose();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else {
            new CandidateDashboard(email);
            dispose();
        }
    }
}
