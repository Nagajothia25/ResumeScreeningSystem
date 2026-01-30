package com.resume;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.sql.*;

public class UploadResumePage extends JFrame {

    private String email;
    private JButton chooseBtn, uploadBtn, backBtn;
    private JLabel fileLabel, statusLabel;
    private File selectedFile;

    public UploadResumePage(String email) {
        this.email = email;

        setTitle("Upload Resume");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Upload Your Resume (PDF Only)", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new GridLayout(5, 1, 10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        chooseBtn = new JButton("Choose PDF File");
        chooseBtn.addActionListener(e -> choosePDF());

        uploadBtn = new JButton("Upload Resume");
        uploadBtn.setEnabled(false);
        uploadBtn.addActionListener(e -> uploadResume());

        backBtn = new JButton("Back to Dashboard");
        backBtn.addActionListener(e -> goBack());

        fileLabel = new JLabel("No file selected", SwingConstants.CENTER);
        fileLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(Color.BLUE);

        center.add(fileLabel);
        center.add(chooseBtn);
        center.add(uploadBtn);
        center.add(statusLabel);
        center.add(backBtn);

        add(center, BorderLayout.CENTER);

        checkResumeStatus();

        setVisible(true);
    }

    private void choosePDF() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files", "pdf"));

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();

            if (!selectedFile.getName().toLowerCase().endsWith(".pdf")) {
                JOptionPane.showMessageDialog(this, "Please select a valid PDF file.");
                return;
            }

            if (selectedFile.length() > 5 * 1024 * 1024) {
                JOptionPane.showMessageDialog(this, "File too large! Max 5 MB allowed.");
                return;
            }

            fileLabel.setText("Selected: " + selectedFile.getName());
            uploadBtn.setEnabled(true);
        }
    }

    private void uploadResume() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Please select a PDF first.");
            return;
        }

        if (resumeExistsAlready()) {
            int ch = JOptionPane.showConfirmDialog(this,
                    "You already uploaded a resume.\nDo you want to replace it?",
                    "Confirm Replace", JOptionPane.YES_NO_OPTION);

            if (ch != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String url = "jdbc:oracle:thin:@localhost:1521:xe";
        String user = "SYSTEM";
        String pass = "your_password"; // change

        try (Connection con = DriverManager.getConnection(url, user, pass)) {

            String sql = "UPDATE CANDIDATE_PROFILES SET RESUME = ? WHERE EMAIL = ?";
            PreparedStatement ps = con.prepareStatement(sql);

            FileInputStream fis = new FileInputStream(selectedFile);
            ps.setBinaryStream(1, fis, (int) selectedFile.length());
            ps.setString(2, email);

            int rows = ps.executeUpdate();
            fis.close();
            ps.close();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Resume uploaded successfully!");
                statusLabel.setText("Resume Status: Uploaded");
            } else {
                JOptionPane.showMessageDialog(this, "Profile not found. Upload failed.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error uploading resume: " + ex.getMessage());
        }
    }

    private boolean resumeExistsAlready() {
        String url = "jdbc:oracle:thin:@localhost:1521:xe";
        String user = "SYSTEM";
        String pass = "your_password"; // change

        try (Connection con = DriverManager.getConnection(url, user, pass)) {

            String sql = "SELECT RESUME FROM CANDIDATE_PROFILES WHERE EMAIL = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Blob b = rs.getBlob("RESUME");
                return (b != null && b.length() > 0);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return false;
    }

    private void checkResumeStatus() {
        if (resumeExistsAlready()) {
            statusLabel.setText("Resume Status: Uploaded");
            statusLabel.setForeground(Color.GREEN);
        } else {
            statusLabel.setText("Resume Status: Not Uploaded");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void goBack() {
        new CandidateDashboard(email);
        this.dispose();
    }
}
