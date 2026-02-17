package com.club.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/football_club_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 

    private static Connection connection = null;

    /**
     * Returns a connection to the database.
     * Uses a Singleton-like pattern to ensure we don't open too many connections.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Check if connection is null or closed
            if (connection == null || connection.isClosed()) {
    
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database Connected Successfully!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found!");
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Utility method to close the connection manually if needed.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connection Closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}