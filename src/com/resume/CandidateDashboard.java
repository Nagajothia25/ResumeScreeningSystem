package com.resume;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CandidateDashboard extends JFrame implements ActionListener {

    private final JButton viewProfileBtn = new JButton("View Profile");
    private final JButton editProfileBtn = new JButton("Edit Profile");
    private final JButton submitResumeBtn = new JButton("Submit Resume");
    private final JButton updateResumeBtn = new JButton("Update Resume");
    private final JButton deleteProfileBtn = new JButton("Delete Profile");
    private final JButton logoutBtn = new JButton("Logout");

    private final String email;

    public CandidateDashboard(String email) {
        this.email = email;

        setTitle("Candidate Dashboard - Resume Screening System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- HEADER ----------
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel headerLabel = new JLabel("Candidate Dashboard");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        headerLabel.setForeground(new Color(45, 95, 200));
        topPanel.add(headerLabel);
        add(topPanel, BorderLayout.NORTH);

        // ---------- MAIN PANEL ----------
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 248, 252));
        mainPanel.setBorder(new EmptyBorder(60, 80, 60, 80));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.BOTH;

        // ---------- CARD PANEL ----------
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new EmptyBorder(40, 60, 40, 60));
        cardPanel.setPreferredSize(new Dimension(450, 550));
        cardPanel.setMaximumSize(new Dimension(500, 600));

        JLabel titleLabel = new JLabel("Welcome, " + email);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(50, 50, 50));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Manage your candidate profile");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        subtitleLabel.setForeground(new Color(90, 90, 90));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(titleLabel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(subtitleLabel);
        cardPanel.add(Box.createVerticalStrut(30));

        // ---------- BUTTON PANEL ----------
        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 15, 15));
        buttonPanel.setOpaque(true);               // ✅ panel opaque
        buttonPanel.setBackground(Color.WHITE);    // match card background

        JButton[] buttons = {viewProfileBtn, editProfileBtn, submitResumeBtn, updateResumeBtn, deleteProfileBtn, logoutBtn};
        Color mainBlue = new Color(41, 128, 185);
        Color darkBlue = new Color(52, 73, 94);

        for (JButton btn : buttons) {
            btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setOpaque(true);               // ✅ ensures button background shows
            btn.setContentAreaFilled(true);    // ✅ ensures button background fills
            btn.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        }

        viewProfileBtn.setBackground(mainBlue);
        editProfileBtn.setBackground(mainBlue);
        submitResumeBtn.setBackground(mainBlue);
        updateResumeBtn.setBackground(mainBlue);
        deleteProfileBtn.setBackground(new Color(192, 57, 43)); // red
        logoutBtn.setBackground(darkBlue);

        for (JButton btn : buttons) buttonPanel.add(btn);

        cardPanel.add(buttonPanel);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(cardPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // ---------- EVENT LISTENERS ----------
        for (JButton btn : buttons) btn.addActionListener(this);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == viewProfileBtn) {
            new ViewProfilePage(email);
            dispose();
        } else if (src == editProfileBtn) {
            new EditProfilePage(email);
            dispose();
        } else if (src == submitResumeBtn) {
            new SubmitResumePage(email);
            dispose();
        } else if (src == updateResumeBtn) {
            new UpdateResumePage(email);
            dispose();
        } else if (src == deleteProfileBtn) {
            deleteProfile();
        } else if (src == logoutBtn) {
            JOptionPane.showMessageDialog(this, "Logged out successfully!");
            new RoleSelectionPage();
            dispose();
        }
    }

    private void deleteProfile() {
        JDialog confirmDialog = new JDialog(this, "Confirm Delete", true);
        confirmDialog.setSize(400, 180);
        confirmDialog.setLayout(new BorderLayout());
        confirmDialog.setLocationRelativeTo(this);
        confirmDialog.getContentPane().setBackground(Color.WHITE);

        JLabel msg = new JLabel("Are you sure you want to delete your profile?", SwingConstants.CENTER);
        msg.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        msg.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        msg.setForeground(new Color(60, 60, 60));
        confirmDialog.add(msg, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton yesBtn = new JButton("Yes, Delete");
        yesBtn.setBackground(new Color(220, 53, 69));
        yesBtn.setForeground(Color.WHITE);
        yesBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        yesBtn.setFocusPainted(false);
        yesBtn.setOpaque(true);
        yesBtn.setContentAreaFilled(true);
        yesBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        JButton noBtn = new JButton("Cancel");
        noBtn.setBackground(new Color(230, 230, 230));
        noBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        noBtn.setFocusPainted(false);
        noBtn.setOpaque(true);
        noBtn.setContentAreaFilled(true);
        noBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        btnPanel.add(yesBtn);
        btnPanel.add(noBtn);
        confirmDialog.add(btnPanel, BorderLayout.SOUTH);

        yesBtn.addActionListener(ev -> {
            try (Connection conn = DBConnection.getConnection()) {
                String sql1 = "DELETE FROM CANDIDATE_PROFILES WHERE CANDIDATE_ID=(SELECT CANDIDATE_ID FROM CANDIDATE_USERS WHERE EMAIL=?)";
                try (PreparedStatement ps1 = conn.prepareStatement(sql1)) {
                    ps1.setString(1, email);
                    ps1.executeUpdate();
                }
                String sql2 = "DELETE FROM CANDIDATE_USERS WHERE EMAIL=?";
                try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                    ps2.setString(1, email);
                    ps2.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "Your profile has been permanently deleted.");
                new RoleSelectionPage();
                dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error deleting profile: " + ex.getMessage());
            }
            confirmDialog.dispose();
        });

        noBtn.addActionListener(ev -> confirmDialog.dispose());

        confirmDialog.setVisible(true);
    }

    public static void main(String[] args) {
        // ---------- GLOBAL BUTTON STYLE ----------
        UIManager.put("Button.background", new Color(41, 128, 185));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 17));
        UIManager.put("Button.focusPainted", false);
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(12, 25, 12, 25));

        SwingUtilities.invokeLater(() -> new CandidateDashboard("user@example.com"));
    }
}
