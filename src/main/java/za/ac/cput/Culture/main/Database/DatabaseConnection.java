package za.ac.cput.culture.main.Database;

import java.sql.*;

/**
 * Database Connection Utility
 * Handles ONLY connection to Derby database
 * Tables must be created manually in NetBeans Services tab
 */
public class DatabaseConnection {
    
    // Database configuration
    private static final String DB_URL = "jdbc:derby://localhost:1527/App";
    private static final String DB_USERNAME = "App";
    private static final String DB_PASSWORD = "12345";
    private static final String DB_DRIVER = "org.apache.derby.jdbc.ClientDriver";
    
    private static Connection connection = null;
    
    /**
     * Gets database connection
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName(DB_DRIVER);
                connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
                System.out.println("✓ Database connected successfully");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Derby driver not found", e);
            }
        }
        return connection;
    }
    
    /**
     * Tests database connection
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("✗ Connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Closes database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Verifies required tables exist
     */
    public static boolean verifyTables() {
        String[] tables = {"CUSTOMERS", "PRODUCTS", "CART", "ORDERS", "ORDER_ITEMS"};
        
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            
            for (String table : tables) {
                try (ResultSet rs = meta.getTables(null, "APP", table, new String[]{"TABLE"})) {
                    if (!rs.next()) {
                        System.err.println("✗ Table not found: " + table);
                        return false;
                    }
                }
            }
            System.out.println("✓ All tables verified");
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Table verification failed: " + e.getMessage());
            return false;
        }
    }
}