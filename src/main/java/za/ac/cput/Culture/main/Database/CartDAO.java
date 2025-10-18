package za.ac.cput.culture.main.Database;

import java.sql.*;
import java.util.ArrayList;
import za.ac.cput.culture.main.model.CartItem;
import za.ac.cput.culture.main.model.Product;

/**
 * Cart Data Access Object
 * Handles ALL shopping cart database operations using PreparedStatements
 */
public class CartDAO {
    
    private ProductDAO productDAO = new ProductDAO();
    
    /**
     * Adds item to cart
     */
    public CartItem addToCart(int customerId, int productId, int quantity) {
        // Check if item already exists
        String checkSql = "SELECT * FROM CART WHERE CUSTOMER_ID = ? AND PRODUCT_ID = ?";
        String insertSql = "INSERT INTO CART (CUSTOMER_ID, PRODUCT_ID, QUANTITY) VALUES (?, ?, ?)";
        String updateSql = "UPDATE CART SET QUANTITY = QUANTITY + ? WHERE CUSTOMER_ID = ? AND PRODUCT_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // Check if item exists
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, customerId);
                checkStmt.setInt(2, productId);
                
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        // Update existing item
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setInt(1, quantity);
                            updateStmt.setInt(2, customerId);
                            updateStmt.setInt(3, productId);
                            updateStmt.executeUpdate();
                            
                            // Get updated cart item
                            Product product = productDAO.getProductById(productId);
                            int newQuantity = rs.getInt("QUANTITY") + quantity;
                            CartItem cartItem = new CartItem(customerId, product, newQuantity);
                            cartItem.setCartItemId(rs.getInt("CART_ID"));
                            return cartItem;
                        }
                    } else {
                        // Insert new item
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                            insertStmt.setInt(1, customerId);
                            insertStmt.setInt(2, productId);
                            insertStmt.setInt(3, quantity);
                            
                            int rows = insertStmt.executeUpdate();
                            if (rows > 0) {
                                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                                    if (keys.next()) {
                                        Product product = productDAO.getProductById(productId);
                                        CartItem cartItem = new CartItem(customerId, product, quantity);
                                        cartItem.setCartItemId(keys.getInt(1));
                                        return cartItem;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding to cart: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Gets all cart items for a customer
     */
    public ArrayList<CartItem> getCartItems(int customerId) {
        ArrayList<CartItem> items = new ArrayList<>();
        String sql = "SELECT C.CART_ID, C.CUSTOMER_ID, C.QUANTITY, C.DATE_ADDED, " +
                    "P.PRODUCT_ID, P.PRODUCT_NAME, P.DESCRIPTION, P.PRICE, P.BRAND, " +
                    "P.CATEGORY, P.STYLE, P.SIZE, P.COLOR, P.MATERIAL, P.STOCK_QUANTITY, " +
                    "P.IMAGE_URL, P.IS_AVAILABLE " +
                    "FROM CART C " +
                    "JOIN PRODUCTS P ON C.PRODUCT_ID = P.PRODUCT_ID " +
                    "WHERE C.CUSTOMER_ID = ? " +
                    "ORDER BY C.DATE_ADDED DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("PRODUCT_ID"));
                    product.setName(rs.getString("PRODUCT_NAME"));
                    product.setDescription(rs.getString("DESCRIPTION"));
                    product.setPrice(rs.getDouble("PRICE"));
                    product.setBrand(rs.getString("BRAND"));
                    product.setCategory(rs.getString("CATEGORY"));
                    product.setStyle(rs.getString("STYLE"));
                    product.setSize(rs.getString("SIZE"));
                    product.setColor(rs.getString("COLOR"));
                    product.setMaterial(rs.getString("MATERIAL"));
                    product.setStockQuantity(rs.getInt("STOCK_QUANTITY"));
                    product.setImageUrl(rs.getString("IMAGE_URL"));
                    product.setAvailable(rs.getBoolean("IS_AVAILABLE"));
                    
                    CartItem cartItem = new CartItem(customerId, product, rs.getInt("QUANTITY"));
                    cartItem.setCartItemId(rs.getInt("CART_ID"));
                    items.add(cartItem);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting cart items: " + e.getMessage());
        }
        return items;
    }
    
    /**
     * Updates cart item quantity
     */
    public boolean updateCartItemQuantity(int cartId, int quantity) {
        String sql = "UPDATE CART SET QUANTITY = ? WHERE CART_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, cartId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating cart quantity: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Removes item from cart
     */
    public boolean removeFromCart(int cartId) {
        String sql = "DELETE FROM CART WHERE CART_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, cartId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error removing from cart: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Clears all cart items for a customer
     */
    public boolean clearCart(int customerId) {
        String sql = "DELETE FROM CART WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error clearing cart: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Gets cart total for a customer
     */
    public double getCartTotal(int customerId) {
        String sql = "SELECT SUM(C.QUANTITY * P.PRICE) AS TOTAL " +
                    "FROM CART C " +
                    "JOIN PRODUCTS P ON C.PRODUCT_ID = P.PRODUCT_ID " +
                    "WHERE C.CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("TOTAL");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting cart total: " + e.getMessage());
        }
        return 0.0;
    }
    
    /**
     * Gets cart item count for a customer
     */
    public int getCartItemCount(int customerId) {
        String sql = "SELECT SUM(QUANTITY) AS TOTAL FROM CART WHERE CUSTOMER_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("TOTAL");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting cart item count: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Checks if product is in cart
     */
    public boolean isProductInCart(int customerId, int productId) {
        String sql = "SELECT COUNT(*) FROM CART WHERE CUSTOMER_ID = ? AND PRODUCT_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, customerId);
            pstmt.setInt(2, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking product in cart: " + e.getMessage());
        }
        return false;
    }
}