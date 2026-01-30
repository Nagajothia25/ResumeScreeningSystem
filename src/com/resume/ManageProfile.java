package com.resume;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManageProfile extends JFrame implements ActionListener {
    private final String email;
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField skillField = new JTextField();
    private final JButton saveBtn = new JButton("Save Changes");
    private final JButton cancelBtn = new JButton("Cancel");

    public ManageProfile(String email) {
        this.email = email;
        setTitle("Manage Profile");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Manage Profile", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(25));

        panel.add(createField("Name", nameField));
        panel.add(Box.createVerticalStrut(15));

        panel.add(createField("Email", emailField));
        emailField.setEditable(false); // cannot change email
        panel.add(Box.createVerticalStrut(15));

        panel.add(createField("Skill", skillField));
        panel.add(Box.createVerticalStrut(25));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(Color.WHITE);

        Color blue = new Color(41, 128, 185);
        Color red = new Color(231, 76, 60);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 14);

        saveBtn.setBackground(blue);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(btnFont);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        cancelBtn.setBackground(red);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(btnFont);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        saveBtn.addActionListener(this);
        cancelBtn.addActionListener(e -> dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        panel.add(btnPanel);
        add(panel, BorderLayout.CENTER);

        loadProfileDetails();
        setVisible(true);
    }

    private JPanel createField(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lbl, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void loadProfileDetails() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT NAME, EMAIL, SKILL FROM HR_USERS WHERE EMAIL=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("NAME"));
                emailField.setText(rs.getString("EMAIL"));
                skillField.setText(rs.getString("SKILL"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading profile: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String name = nameField.getText().trim();
        String skill = skillField.getText().trim();

        if (name.isEmpty() || skill.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields except email must be filled!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE HR_USERS SET NAME=?, SKILL=? WHERE EMAIL=?");
            ps.setString(1, name);
            ps.setString(2, skill);
            ps.setString(3, email);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "No record found for this email!");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating profile: " + ex.getMessage());
        }
    }
}
