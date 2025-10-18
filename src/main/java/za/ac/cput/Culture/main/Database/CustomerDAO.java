package za.ac.cput.culture.main.Database;

import java.sql.*;
import za.ac.cput.culture.main.model.User;

/**
 * Customer Data Access Object
 * Handles ALL customer/user database operations using PreparedStatements
 */
public class CustomerDAO {
    
    /**
     * Adds new customer to database
     */
    public User addCustomer(String username, String email, String password, 
                           String firstName, String lastName) {
        String sql = "INSERT INTO CUSTOMERS (USERNAME, EMAIL, PASSWORD, FIRST_NAME, LAST_NAME) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, password);
            pstmt.setString(4, firstName);
            pstmt.setString(5, lastName);
            
            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        User user = new User(username, email, password, firstName, lastName);
                        user.setUserId(rs.getInt(1));
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding customer: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Authenticates customer login
     */
    public User authenticateCustomer(String username, String password) {
        String sql = "SELECT * FROM CUSTOMERS WHERE USERNAME = ? AND PASSWORD = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    updateLastLogin(user.getUserId());
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating customer: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Gets customer by ID
     */
    public User getCustomerById(int customerId) {
        String sql = "SELECT * FROM CUSTOMERS WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting customer: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Checks if username exists
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM CUSTOMERS WHERE USERNAME = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Checks if email exists
     */
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM CUSTOMERS WHERE EMAIL = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking email: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Updates customer profile
     */
    public boolean updateCustomer(User user) {
        String sql = "UPDATE CUSTOMERS SET FIRST_NAME = ?, LAST_NAME = ?, PHONE_NUMBER = ?, " +
                    "ADDRESS = ?, PREFERRED_SIZE = ?, PREFERRED_STYLE = ?, PREFERRED_BRANDS = ? " +
                    "WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getFirstName());
            pstmt.setString(2, user.getLastName());
            pstmt.setString(3, user.getPhoneNumber());
            pstmt.setString(4, user.getAddress());
            pstmt.setString(5, user.getPreferredSize());
            pstmt.setString(6, user.getPreferredStyle());
            pstmt.setString(7, user.getPreferredBrands());
            pstmt.setInt(8, user.getUserId());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Updates customer password
     */
    public boolean updatePassword(int customerId, String newPassword) {
        String sql = "UPDATE CUSTOMERS SET PASSWORD = ? WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newPassword);
            pstmt.setInt(2, customerId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Updates last login timestamp
     */
    private void updateLastLogin(int customerId) {
        String sql = "UPDATE CUSTOMERS SET LAST_LOGIN = CURRENT_TIMESTAMP WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
        }
    }
    
    /**
     * Deletes customer
     */
    public boolean deleteCustomer(int customerId) {
        String sql = "DELETE FROM CUSTOMERS WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting customer: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Maps ResultSet to User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("CUSTOMER_ID"));
        user.setUsername(rs.getString("USERNAME"));
        user.setEmail(rs.getString("EMAIL"));
        user.setPassword(rs.getString("PASSWORD"));
        user.setFirstName(rs.getString("FIRST_NAME"));
        user.setLastName(rs.getString("LAST_NAME"));
        user.setPhoneNumber(rs.getString("PHONE_NUMBER"));
        user.setAddress(rs.getString("ADDRESS"));
        user.setPreferredSize(rs.getString("PREFERRED_SIZE"));
        user.setPreferredStyle(rs.getString("PREFERRED_STYLE"));
        user.setPreferredBrands(rs.getString("PREFERRED_BRANDS"));
        return user;
    }
}