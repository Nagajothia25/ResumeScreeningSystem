package com.resume;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;

public class UpdateResumePage extends JFrame implements ActionListener {

    private final JTextField qualificationField = new JTextField();
    private final JTextField experienceField = new JTextField();
    private final JTextField skillsField = new JTextField();
    private final JButton uploadCertBtn = new JButton("Choose Certificate (optional)");
    private final JButton uploadResumeBtn = new JButton("Choose Resume (optional)");
    private final JButton updateBtn = new JButton("Update");
    private final JButton backBtn = new JButton("Back");
    private File certFile;
    private File resumeFile;
    private final JLabel certLabel = new JLabel("No file selected");
    private final JLabel resumeLabel = new JLabel("No file selected");
    private final String email;

    public UpdateResumePage(String email) {
        this.email = email;
        setTitle("Update Resume");
        setSize(600, 450);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color bgColor = new Color(240, 248, 255);
        Color btnColor = new Color(0, 123, 255);
        setBackground(bgColor);

        // Title
        JLabel titleLabel = new JLabel("Update Resume", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(bgColor);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 15);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Qualification
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        JLabel qualLbl = new JLabel("Qualification:");
        qualLbl.setFont(labelFont);
        formPanel.add(qualLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        qualificationField.setFont(fieldFont);
        formPanel.add(qualificationField, gbc);

        // Experience
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0.3;
        JLabel expLbl = new JLabel("Experience:");
        expLbl.setFont(labelFont);
        formPanel.add(expLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        experienceField.setFont(fieldFont);
        formPanel.add(experienceField, gbc);

        // Skills
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0.3;
        JLabel skillsLbl = new JLabel("Skills:");
        skillsLbl.setFont(labelFont);
        formPanel.add(skillsLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        skillsField.setFont(fieldFont);
        formPanel.add(skillsField, gbc);

        // Certificate
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0.3;
        JLabel certLbl = new JLabel("Certificate:");
        certLbl.setFont(labelFont);
        formPanel.add(certLbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JPanel certPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        certPanel.setBackground(bgColor);
        uploadCertBtn.setBackground(btnColor);
        uploadCertBtn.setForeground(Color.WHITE);
        uploadCertBtn.setFocusPainted(false);
        certPanel.add(uploadCertBtn);
        certLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        certPanel.add(certLabel);
        formPanel.add(certPanel, gbc);

        // Resume
        gbc.gridy++;
        gbc.gridx = 0; gbc.weightx = 0.3;
        JLabel resumeLblComp = new JLabel("Resume:");
        resumeLblComp.setFont(labelFont);
        formPanel.add(resumeLblComp, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JPanel resumePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        resumePanel.setBackground(bgColor);
        uploadResumeBtn.setBackground(btnColor);
        uploadResumeBtn.setForeground(Color.WHITE);
        uploadResumeBtn.setFocusPainted(false);
        resumePanel.add(uploadResumeBtn);
        resumeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        resumePanel.add(resumeLabel);
        formPanel.add(resumePanel, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(bgColor);

        updateBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        updateBtn.setBackground(new Color(0, 128, 0));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);

        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setBackground(new Color(220, 53, 69));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);

        btnPanel.add(backBtn);
        btnPanel.add(updateBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // Action Listeners
        uploadCertBtn.addActionListener(this);
        uploadResumeBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        backBtn.addActionListener(this);

        loadCurrent();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadCurrent() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT QUALIFICATION, EXPERIENCE, SKILLS FROM CANDIDATE_PROFILES p " +
                    "JOIN CANDIDATE_USERS u ON p.CANDIDATE_ID=u.CANDIDATE_ID WHERE u.EMAIL=?";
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
        if (e.getSource() == uploadCertBtn) {
            JFileChooser chooser = new JFileChooser();
            int r = chooser.showOpenDialog(this);
            if (r == JFileChooser.APPROVE_OPTION) {
                certFile = chooser.getSelectedFile();
                certLabel.setText(certFile.getName());
            }
        } else if (e.getSource() == uploadResumeBtn) {
            JFileChooser chooser = new JFileChooser();
            int r = chooser.showOpenDialog(this);
            if (r == JFileChooser.APPROVE_OPTION) {
                resumeFile = chooser.getSelectedFile();
                resumeLabel.setText(resumeFile.getName());
            }
        } else if (e.getSource() == updateBtn) {
            try (Connection conn = DBConnection.getConnection()) {

                String checkSql = "SELECT COUNT(*) FROM CANDIDATE_PROFILES WHERE CANDIDATE_ID = " +
                        "(SELECT CANDIDATE_ID FROM CANDIDATE_USERS WHERE EMAIL=?)";
                PreparedStatement psCheck = conn.prepareStatement(checkSql);
                psCheck.setString(1, email);
                ResultSet rs = psCheck.executeQuery();
                boolean exists = false;
                if (rs.next()) exists = rs.getInt(1) > 0;

                String sql;
                if (exists) {
                    sql = "UPDATE CANDIDATE_PROFILES " +
                            "SET QUALIFICATION=?, EXPERIENCE=?, SKILLS=?, CERTIFICATE=?, RESUME=? " +
                            "WHERE CANDIDATE_ID = (SELECT CANDIDATE_ID FROM CANDIDATE_USERS WHERE EMAIL=?)";
                } else {
                    sql = "INSERT INTO CANDIDATE_PROFILES (CANDIDATE_ID, QUALIFICATION, EXPERIENCE, SKILLS, CERTIFICATE, RESUME) " +
                            "VALUES ((SELECT CANDIDATE_ID FROM CANDIDATE_USERS WHERE EMAIL=?), ?, ?, ?, ?, ?)";
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    FileInputStream certFis = null;
                    FileInputStream resumeFis = null;
                    try {
                        if (exists) {
                            ps.setString(1, qualificationField.getText());
                            ps.setString(2, experienceField.getText());
                            ps.setString(3, skillsField.getText());

                            if (certFile != null) {
                                certFis = new FileInputStream(certFile);
                                ps.setBinaryStream(4, certFis, (int) certFile.length());
                            } else {
                                ps.setNull(4, Types.BLOB);
                            }

                            if (resumeFile != null) {
                                resumeFis = new FileInputStream(resumeFile);
                                ps.setBinaryStream(5, resumeFis, (int) resumeFile.length());
                            } else {
                                ps.setNull(5, Types.BLOB);
                            }

                            ps.setString(6, email);
                        } else {
                            ps.setString(1, email);
                            ps.setString(2, qualificationField.getText());
                            ps.setString(3, experienceField.getText());
                            ps.setString(4, skillsField.getText());

                            if (certFile != null) {
                                certFis = new FileInputStream(certFile);
                                ps.setBinaryStream(5, certFis, (int) certFile.length());
                            } else {
                                ps.setNull(5, Types.BLOB);
                            }

                            if (resumeFile != null) {
                                resumeFis = new FileInputStream(resumeFile);
                                ps.setBinaryStream(6, resumeFis, (int) resumeFile.length());
                            } else {
                                ps.setNull(6, Types.BLOB);
                            }
                        }

                        ps.executeUpdate();

                    } finally {
                        if (certFis != null) certFis.close();
                        if (resumeFis != null) resumeFis.close();
                    }
                }

                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
                new CandidateDashboard(email);
                dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else if (e.getSource() == backBtn) {
            new CandidateDashboard(email);
            dispose();
        }
    }

}
