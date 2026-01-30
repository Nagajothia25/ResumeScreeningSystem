package com.resume;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;

public class ViewProfilePage extends JFrame implements ActionListener {

    private final JLabel qLabel = new JLabel();
    private final JLabel eLabel = new JLabel();
    private final JLabel sLabel = new JLabel();
    private final JButton downloadBtn = new JButton("Download Resume PDF");
    private final JButton backBtn = new JButton("Back");
    private byte[] resumeBytes;
    private final String email;

    public ViewProfilePage(String email) {
        this.email = email;

        // Frame Setup
        setTitle("View Profile");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 350);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Color.WHITE);

        // Heading
        JLabel titleLabel = new JLabel("Your Profile Details", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(30, 60, 114));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // Profile Info Panel
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 10));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        qLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        eLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        infoPanel.add(qLabel);
        infoPanel.add(eLabel);
        infoPanel.add(sLabel);
        add(infoPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));

        styleButton(downloadBtn, new Color(30, 60, 114), Color.WHITE);
        styleButton(backBtn, Color.WHITE, new Color(30, 60, 114));
        backBtn.setBorder(BorderFactory.createLineBorder(new Color(30, 60, 114)));

        downloadBtn.setEnabled(false);

        btnPanel.add(downloadBtn);
        btnPanel.add(backBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // Actions
        downloadBtn.addActionListener(a -> downloadResume());
        backBtn.addActionListener(this);

        // Load user data
        loadProfile();

        setVisible(true);
    }

    // Button style helper
    private void styleButton(JButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        button.setOpaque(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            new CandidateDashboard(email);
            dispose();
        }
    }

    private void loadProfile() {
        String sql = "SELECT QUALIFICATION, EXPERIENCE, SKILLS, RESUME " +
                     "FROM CANDIDATE_PROFILES p JOIN CANDIDATE_USERS u ON p.CANDIDATE_ID = u.CANDIDATE_ID " +
                     "WHERE u.EMAIL = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    qLabel.setText("📘 Qualification: " + nullSafe(rs.getString("QUALIFICATION")));
                    eLabel.setText("💼 Experience: " + nullSafe(rs.getString("EXPERIENCE")));
                    sLabel.setText("🧠 Skills: " + nullSafe(rs.getString("SKILLS")));

                    Blob b = rs.getBlob("RESUME");
                    if (b != null && b.length() > 0) {
                        resumeBytes = b.getBytes(1, (int) b.length());
                        downloadBtn.setEnabled(true);
                    } else {
                        downloadBtn.setEnabled(false);
                    }
                } else {
                    qLabel.setText("No profile found. Use Submit Resume or Edit Profile.");
                    eLabel.setText("");
                    sLabel.setText("");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading profile: " + ex.getMessage());
        }
    }

    private void downloadResume() {
        if (resumeBytes == null || resumeBytes.length == 0) {
            JOptionPane.showMessageDialog(this, "No resume available to download.");
            return;
        }

        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("resume.pdf"));
            int r = chooser.showSaveDialog(this);
            if (r == JFileChooser.APPROVE_OPTION) {
                File out = chooser.getSelectedFile();
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    fos.write(resumeBytes);
                }
                JOptionPane.showMessageDialog(this, "Resume saved to:\n" + out.getAbsolutePath());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving resume: " + ex.getMessage());
        }
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
