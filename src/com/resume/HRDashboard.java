package com.resume;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import java.util.Vector;
import java.awt.Desktop;

public class HRDashboard extends JFrame implements ActionListener {
    private final String email;
    private final JTextField skillField = new JTextField();
    private final JButton updateBtn = new JButton("Update Skill");
    private final JButton viewBtn = new JButton("View Candidates");

    public HRDashboard(String email) {
        this.email = email;
        setTitle("HR Dashboard - Resume Screening System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- HEADER ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel title = new JLabel("HR Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(45, 95, 200));
        title.setBorder(new EmptyBorder(15, 25, 15, 0));

        JButton logoutBtn = styleButton(new JButton("Logout"), new Color(231, 76, 60), Color.WHITE, new Font("Segoe UI", Font.BOLD, 14));
        logoutBtn.addActionListener(e -> {
            new RoleSelectionPage().setVisible(true);
            dispose();
        });

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ---------- MAIN PANEL ----------
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 248, 252));
        add(mainPanel, BorderLayout.CENTER);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(40, 60, 40, 60));
        card.setPreferredSize(new Dimension(700, 300));

        JLabel welcome = new JLabel("Welcome, " + email);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcome.setForeground(new Color(44, 62, 80));
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Manage your profile and view candidates");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(90, 90, 90));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(welcome);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));

        JLabel skillLabel = new JLabel("Skill to filter by:");
        skillLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        skillLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(skillLabel);
        card.add(Box.createVerticalStrut(10));

        skillField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        skillField.setMaximumSize(new Dimension(300, 35));
        skillField.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(skillField);
        card.add(Box.createVerticalStrut(20));

        // ---------- BUTTON PANEL ----------
        Color blue = new Color(41, 128, 185);
        Color green = new Color(39, 174, 96);
        Color purple = new Color(155, 89, 182);
        Font btnFont = new Font("Segoe UI", Font.BOLD, 15);

        styleButton(updateBtn, blue, Color.WHITE, btnFont);
        styleButton(viewBtn, green, Color.WHITE, btnFont);

        JButton manageProfileBtn = styleButton(new JButton("Manage Profile"), purple, Color.WHITE, btnFont);
        manageProfileBtn.addActionListener(e -> new ManageProfile(email));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(card.getBackground());
        btnPanel.add(updateBtn);
        btnPanel.add(viewBtn);
        btnPanel.add(manageProfileBtn);

        card.add(btnPanel);

        updateBtn.addActionListener(this);
        viewBtn.addActionListener(this);

        mainPanel.add(card);

        prefillSkill();
        setVisible(true);
    }

    // ---------- HELPER METHOD ----------
    private JButton styleButton(JButton btn, Color bg, Color fg, Font font) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(font);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        return btn;
    }

    // Prefill HR skill if exists
    private void prefillSkill() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT SKILL FROM HR_USERS WHERE EMAIL=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String existingSkill = rs.getString("SKILL");
                    if (existingSkill != null)
                        skillField.setText(existingSkill);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == updateBtn) updateSkill();
        else if (src == viewBtn) viewCandidates();
    }

    private void updateSkill() {
        String skill = skillField.getText().trim();
        if (skill.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a skill!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE HR_USERS SET SKILL=? WHERE EMAIL=?")) {
            ps.setString(1, skill);
            ps.setString(2, email);
            int rows = ps.executeUpdate();

            if (rows > 0)
                JOptionPane.showMessageDialog(this, "Skill updated successfully!");
            else
                JOptionPane.showMessageDialog(this, "Error: Email not found!");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating skill: " + ex.getMessage());
        }
    }

    private void viewCandidates() {
        String skill = skillField.getText().trim();
        if (skill.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a skill to filter by!");
            return;
        }

        String sqlCandidates =
                "SELECT u.NAME, u.EMAIL, p.SKILLS " +
                "FROM CANDIDATE_USERS u " +
                "JOIN CANDIDATE_PROFILES p ON u.CANDIDATE_ID = p.CANDIDATE_ID " +
                "WHERE LOWER(p.SKILLS) LIKE LOWER(?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlCandidates)) {

            ps.setString(1, "%" + skill + "%");
            try (ResultSet rs = ps.executeQuery()) {
                javax.swing.table.TableModel model = buildTableModel(rs);
                if (model.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No candidates found with skill: " + skill);
                    return;
                }
                showFilteredCandidatesDialog(skill, model);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error viewing candidates: " + ex.getMessage());
        }
    }

    private void showFilteredCandidatesDialog(String skill, javax.swing.table.TableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(700, 300));

        JButton openResumeBtn = styleButton(new JButton("Open Resume"), new Color(41, 128, 185), Color.WHITE, new Font("Segoe UI", Font.BOLD, 14));
        JButton closeBtn = styleButton(new JButton("Close"), new Color(231, 76, 60), Color.WHITE, new Font("Segoe UI", Font.BOLD, 14));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.add(openResumeBtn);
        btns.add(closeBtn);

        JDialog dialog = new JDialog(this, "Candidates (filtered by: " + skill + ")", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(btns, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        openResumeBtn.addActionListener(ae -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Please select a candidate first.");
                return;
            }
            String candidateEmail = table.getValueAt(row, 1).toString();
            openCandidateResume(candidateEmail, dialog);
        });

        closeBtn.addActionListener(ae -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void openCandidateResume(String candidateEmail, Component parent) {
        String sql = "SELECT RESUME FROM CANDIDATE_PROFILES p " +
                     "JOIN CANDIDATE_USERS u ON p.CANDIDATE_ID = u.CANDIDATE_ID " +
                     "WHERE u.EMAIL = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, candidateEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Blob b = rs.getBlob("RESUME");
                    if (b == null || b.length() == 0) {
                        JOptionPane.showMessageDialog(parent, "This candidate did not upload a resume.");
                        return;
                    }

                    byte[] pdfBytes = b.getBytes(1, (int) b.length());
                    File tempFile = File.createTempFile("resume_" + candidateEmail.replaceAll("[^a-zA-Z0-9\\.\\-]", "_"), ".pdf");
                    tempFile.deleteOnExit();
                    try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                        fos.write(pdfBytes);
                    }

                    if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(tempFile);
                } else {
                    JOptionPane.showMessageDialog(parent, "Candidate profile not found for: " + candidateEmail);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error loading resume: " + ex.getMessage());
        }
    }

    private static javax.swing.table.TableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();

        Vector<String> columnNames = new Vector<>();
        for (int i = 1; i <= columnCount; i++) columnNames.add(meta.getColumnName(i));

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columnCount; i++) row.add(rs.getObject(i));
            data.add(row);
        }

        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }
}
