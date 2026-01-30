package com.resume;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;

public class SubmitResumePage extends JFrame implements ActionListener {

    private final JTextField qualificationField = new JTextField();
    private final JTextField experienceField = new JTextField();
    private final JTextField skillsField = new JTextField();
    private final JButton uploadCertBtn = new JButton("Choose Certificate");
    private final JButton uploadResumeBtn = new JButton("Choose Resume");
    private final JButton submitBtn = new JButton("Submit");
    private final JButton backBtn = new JButton("Back");
    private File certFile;
    private File resumeFile;
    private final JLabel certLabel = new JLabel("No file selected");
    private final JLabel resumeLabel = new JLabel("No file selected");
    private final String email;

    public SubmitResumePage(String email) {
        this.email = email;

        setTitle("Submit/Update Resume");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color bgColor = new Color(240, 248, 255);
        Color btnColor = new Color(0, 123, 255);
        Color textColor = new Color(50, 50, 50);
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 15);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Title
        JLabel title = new JLabel("Submit Your Resume", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(25, 25, 112));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(bgColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Qualification
        JLabel qualificationLbl = new JLabel("Qualification:");
        qualificationLbl.setFont(labelFont);
        qualificationLbl.setForeground(textColor);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(qualificationLbl, gbc);

        qualificationField.setFont(fieldFont);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(qualificationField, gbc);

        // Experience
        JLabel experienceLbl = new JLabel("Experience:");
        experienceLbl.setFont(labelFont);
        experienceLbl.setForeground(textColor);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        formPanel.add(experienceLbl, gbc);

        experienceField.setFont(fieldFont);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(experienceField, gbc);

        // Skills
        JLabel skillsLbl = new JLabel("Skills:");
        skillsLbl.setFont(labelFont);
        skillsLbl.setForeground(textColor);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        formPanel.add(skillsLbl, gbc);

        skillsField.setFont(fieldFont);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(skillsField, gbc);

        // Certificate upload
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        JLabel uploadCertLbl = new JLabel("Certificate:");
        uploadCertLbl.setFont(labelFont);
        uploadCertLbl.setForeground(textColor);
        formPanel.add(uploadCertLbl, gbc);

        JPanel certPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        certPanel.setBackground(bgColor);
        uploadCertBtn.setBackground(btnColor);
        uploadCertBtn.setForeground(Color.WHITE);
        uploadCertBtn.setFont(fieldFont);
        uploadCertBtn.setFocusPainted(false);
        uploadCertBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        certPanel.add(uploadCertBtn);
        certLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        certPanel.add(certLabel);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(certPanel, gbc);

        // Resume upload
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.3;
        JLabel uploadResumeLbl = new JLabel("Resume:");
        uploadResumeLbl.setFont(labelFont);
        uploadResumeLbl.setForeground(textColor);
        formPanel.add(uploadResumeLbl, gbc);

        JPanel resumePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        resumePanel.setBackground(bgColor);
        uploadResumeBtn.setBackground(btnColor);
        uploadResumeBtn.setForeground(Color.WHITE);
        uploadResumeBtn.setFont(fieldFont);
        uploadResumeBtn.setFocusPainted(false);
        uploadResumeBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        resumePanel.add(uploadResumeBtn);
        resumeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        resumePanel.add(resumeLabel);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(resumePanel, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(bgColor);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 20, 0));

        submitBtn.setBackground(new Color(0, 128, 0));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(fieldFont);
        submitBtn.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));

        backBtn.setBackground(new Color(220, 53, 69));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(fieldFont);
        backBtn.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));

        btnPanel.add(backBtn);
        btnPanel.add(submitBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // Listeners
        uploadCertBtn.addActionListener(this);
        uploadResumeBtn.addActionListener(this);
        submitBtn.addActionListener(this);
        backBtn.addActionListener(this);

        setVisible(true);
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
        } 
        else if (e.getSource() == uploadResumeBtn) {
            JFileChooser chooser = new JFileChooser();
            int r = chooser.showOpenDialog(this);
            if (r == JFileChooser.APPROVE_OPTION) {
                resumeFile = chooser.getSelectedFile();
                resumeLabel.setText(resumeFile.getName());
            }
        }
        else if (e.getSource() == submitBtn) {
            try (Connection conn = DBConnection.getConnection()) {

                // Check if profile exists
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

                JOptionPane.showMessageDialog(this, "Resume and Certificate submitted successfully!");
                new CandidateDashboard(email);
                dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
        else if (e.getSource() == backBtn) {
            new CandidateDashboard(email);
            dispose();
        }
    }
}
