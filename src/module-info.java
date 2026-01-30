module resumes {
    requires java.desktop;   // for Swing, AWT (JFrame, JButton, JLabel, etc.)
    requires java.sql;       // for JDBC (Connection, DriverManager, etc.)
    exports com.resume;
}
