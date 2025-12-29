package com.stationery.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class DatabaseConnection {
    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());
 
    private static final String DB_URL = "jdbc:sqlserver://localhost\\SQLEXPRESS02;databaseName=StationeryStoreDB;encrypt=true;trustServerCertificate=true";
    private static final String DB_USER = "mochi";
    private static final String DB_PASSWORD = "123456"; // Thay bằng password của bạn
    
    private static Connection connection = null;
    
    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            logger.info("SQL Server JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            logger.severe("Failed to load SQL Server JDBC Driver: " + e.getMessage());
        }
    }
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                logger.info("Database connection established successfully");
            } catch (SQLException e) {
                logger.severe("Failed to establish database connection: " + e.getMessage());
                throw e;
            }
        }
        return connection;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                logger.info("Database connection closed successfully");
            } catch (SQLException e) {
                logger.severe("Failed to close database connection: " + e.getMessage());
            }
        }
    }
    
    public static void testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                logger.info("Database connection test: SUCCESS");
                System.out.println("✅ Connected to SQL Server successfully!");
            }
        } catch (SQLException e) {
            logger.severe("Database connection test: FAILED - " + e.getMessage());
            System.err.println("❌ Connection failed: " + e.getMessage());
        }
    }
}