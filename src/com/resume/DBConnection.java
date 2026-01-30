package com.resume;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Adjust these constants to match your environment
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USER = "resume";
    private static final String PASSWORD = "resume";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        // Load driver (optional on modern JDKs but safe)
        Class.forName("oracle.jdbc.driver.OracleDriver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // quick test
    public static void main(String[] args) {
        try (Connection c = getConnection()) {
            System.out.println("Connected: " + (c != null && !c.isClosed()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
