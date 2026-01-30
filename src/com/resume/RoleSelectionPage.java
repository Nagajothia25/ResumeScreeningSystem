package com.resume;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RoleSelectionPage extends JFrame implements ActionListener {
    JButton hrButton, candidateButton;

    public RoleSelectionPage() {
        setTitle("Resume Screening System - Your Gateway to Talent");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- HEADER ----------
        JPanel topNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        topNavPanel.setBackground(Color.WHITE);
        topNavPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        JLabel logoLabel = new JLabel("RESUME SCREENING SYSTEM");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logoLabel.setForeground(new Color(40, 100, 200));
        topNavPanel.add(logoLabel);

        JPanel fullNav = new JPanel(new BorderLayout());
        fullNav.add(topNavPanel, BorderLayout.WEST);
        add(fullNav, BorderLayout.NORTH);

        // ---------- MAIN CONTENT ----------
        JPanel mainContentPanel = new JPanel(new GridBagLayout());
        mainContentPanel.setBackground(new Color(245, 248, 252));
        mainContentPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.BOTH;

        // Left section: text
        JPanel textSection = new JPanel();
        textSection.setLayout(new BoxLayout(textSection, BoxLayout.Y_AXIS));
        textSection.setOpaque(false);

        JLabel titleLabel = new JLabel("<html>Transform the way you recruit.</html>");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 54));
        titleLabel.setForeground(new Color(40, 40, 40));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textSection.add(titleLabel);
        textSection.add(Box.createVerticalStrut(20));

        JTextArea descriptionArea = new JTextArea(
                "AI-powered Resume Screening Software designed to source and hire candidates faster.\n" +
                "Tailored for HR teams, recruitment agencies, and headhunters."
        );
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        descriptionArea.setForeground(new Color(80, 80, 80));
        descriptionArea.setOpaque(false);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setMaximumSize(new Dimension(500, 200));
        descriptionArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        textSection.add(descriptionArea);
        textSection.add(Box.createVerticalStrut(40));

        // Role selection buttons
        JPanel roleButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        roleButtonsPanel.setOpaque(false);

        hrButton = createRoleButton("HR Portal", new Color(40, 100, 200));
        hrButton.addActionListener(this);
        roleButtonsPanel.add(hrButton);

        candidateButton = createRoleButton("Candidate Login", new Color(40, 100, 200));
        candidateButton.addActionListener(this);
        roleButtonsPanel.add(candidateButton);

        roleButtonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textSection.add(roleButtonsPanel);
        textSection.add(Box.createVerticalStrut(20));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        mainContentPanel.add(textSection, gbc);

        // Right section: image
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel heroImageLabel = new JLabel();
        try {
            ImageIcon originalIcon = new ImageIcon(getClass().getResource("/com/resume/images/resume_screening_hero.png"));
            Image image = originalIcon.getImage().getScaledInstance(700, -1, Image.SCALE_SMOOTH);
            heroImageLabel.setIcon(new ImageIcon(image));
        } catch (Exception e) {
            System.err.println("Hero image not found: /com/resume/images/resume_screening_hero.png");
            heroImageLabel.setText(" [Image Placeholder] ");
            heroImageLabel.setFont(new Font("Arial", Font.ITALIC, 20));
            heroImageLabel.setForeground(Color.LIGHT_GRAY);
        }
        mainContentPanel.add(heroImageLabel, gbc);

        add(mainContentPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(235, 235, 235));
        footerPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        JLabel quoteLabel = new JLabel(
                "<html>\"This system streamlined our hiring process, saving us countless hours!\"</html>",
                SwingConstants.CENTER
        );
        quoteLabel.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        quoteLabel.setForeground(new Color(70, 70, 70));
        footerPanel.add(quoteLabel, BorderLayout.CENTER);

        add(footerPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createRoleButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == hrButton) {
            new HRLoginPage().setVisible(true);
            dispose();
        } else if (e.getSource() == candidateButton) {
            new CandidateLoginPage().setVisible(true);
            dispose();
        }
    }

    public static void main(String[] args) {
        // Set global button defaults BEFORE creating any frames
        UIManager.put("Button.background", new Color(40, 100, 200));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 18));
        UIManager.put("Button.focusPainted", false);
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(15, 40, 15, 40));

        SwingUtilities.invokeLater(RoleSelectionPage::new);
    }
}
