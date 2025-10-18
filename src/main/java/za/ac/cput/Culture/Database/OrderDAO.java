package za.ac.cput.culture.main.Database;

import java.sql.*;
import java.util.ArrayList;
import za.ac.cput.culture.main.model.CartItem;

/**
 * Order Data Access Object
 * Handles ALL order database operations using PreparedStatements and Transactions
 */
public class OrderDAO {
    
    private CartDAO cartDAO = new CartDAO();
    private ProductDAO productDAO = new ProductDAO();
    
    /**
     * Creates order from cart items (using transaction)
     */
    public boolean createOrder(int customerId, String deliveryAddress) {
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Get cart items
            ArrayList<CartItem> cartItems = cartDAO.getCartItems(customerId);
            if (cartItems.isEmpty()) {
                return false;
            }
            
            // Calculate totals
            double subtotal = cartDAO.getCartTotal(customerId);
            double deliveryFee = 50.00;
            double total = subtotal + deliveryFee;
            String orderNumber = "ORD" + System.currentTimeMillis();
            
            // Insert order
            String orderSql = "INSERT INTO ORDERS (ORDER_NUMBER, CUSTOMER_ID, TOTAL_AMOUNT, DELIVERY_FEE, DELIVERY_ADDRESS) " +
                            "VALUES (?, ?, ?, ?, ?)";
            
            int orderId;
            try (PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setString(1, orderNumber);
                orderStmt.setInt(2, customerId);
                orderStmt.setDouble(3, total);
                orderStmt.setDouble(4, deliveryFee);
                orderStmt.setString(5, deliveryAddress);
                
                int rows = orderStmt.executeUpdate();
                if (rows == 0) {
                    conn.rollback();
                    return false;
                }
                
                try (ResultSet keys = orderStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        orderId = keys.getInt(1);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }
            
            // Insert order items
            String itemSql = "INSERT INTO ORDER_ITEMS (ORDER_ID, PRODUCT_ID, QUANTITY, UNIT_PRICE, SUBTOTAL) " +
                           "VALUES (?, ?, ?, ?, ?)";
            
            try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                for (CartItem item : cartItems) {
                    itemStmt.setInt(1, orderId);
                    itemStmt.setInt(2, item.getProduct().getProductId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setDouble(4, item.getProduct().getPrice());
                    itemStmt.setDouble(5, item.getSubtotal());
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }
            
            // Update product stock
            String stockSql = "UPDATE PRODUCTS SET STOCK_QUANTITY = STOCK_QUANTITY - ? WHERE PRODUCT_ID = ?";
            try (PreparedStatement stockStmt = conn.prepareStatement(stockSql)) {
                for (CartItem item : cartItems) {
                    stockStmt.setInt(1, item.getQuantity());
                    stockStmt.setInt(2, item.getProduct().getProductId());
                    stockStmt.addBatch();
                }
                stockStmt.executeBatch();
            }
            
            // Clear cart
            cartDAO.clearCart(customerId);
            
            conn.commit(); // Commit transaction
            System.out.println("✓ Order created successfully: " + orderNumber);
            return true;
            
        } catch (SQLException e) {
            System.err.println("✗ Error creating order: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("✗ Rollback failed: " + ex.getMessage());
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println("✗ Error resetting auto-commit: " + e.getMessage());
                }
            }
        }
        return false;
    }
    
    /**
     * Gets order by ID
     */
    public ResultSet getOrderById(int orderId) {
        String sql = "SELECT * FROM ORDERS WHERE ORDER_ID = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderId);
            return pstmt.executeQuery();
            
        } catch (SQLException e) {
            System.err.println("Error getting order: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Gets all orders for a customer
     */
    public ResultSet getCustomerOrders(int customerId) {
        String sql = "SELECT * FROM ORDERS WHERE CUSTOMER_ID = ? ORDER BY ORDER_DATE DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, customerId);
            return pstmt.executeQuery();
            
        } catch (SQLException e) {
            System.err.println("Error getting customer orders: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Gets order items for an order
     */
    public ResultSet getOrderItems(int orderId) {
        String sql = "SELECT OI.*, P.PRODUCT_NAME, P.BRAND, P.SIZE, P.COLOR " +
                    "FROM ORDER_ITEMS OI " +
                    "JOIN PRODUCTS P ON OI.PRODUCT_ID = P.PRODUCT_ID " +
                    "WHERE OI.ORDER_ID = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, orderId);
            return pstmt.executeQuery();
            
        } catch (SQLException e) {
            System.err.println("Error getting order items: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Updates order status
     */
    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE ORDERS SET ORDER_STATUS = ? WHERE ORDER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating order status: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Cancels order
     */
    public boolean cancelOrder(int orderId) {
        return updateOrderStatus(orderId, "Cancelled");
    }
    
    /**
     * Gets total orders count for a customer
     */
    public int getCustomerOrderCount(int customerId) {
        String sql = "SELECT COUNT(*) FROM ORDERS WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting order count: " + e.getMessage());
        }
        return 0;
    }
}