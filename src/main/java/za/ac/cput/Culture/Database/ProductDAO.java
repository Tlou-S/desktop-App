package za.ac.cput.culture.main.Database;

import java.sql.*;
import java.util.ArrayList;
import javax.swing.JFrame;
import za.ac.cput.culture.main.model.Product;

/**
 * Product Data Access Object
 * Handles ALL product database operations using PreparedStatements
 */
public class ProductDAO {
    
    /**
     * Gets all available products
     */
    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTS WHERE IS_AVAILABLE = true ORDER BY PRODUCT_NAME";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all products: " + e.getMessage());
        }
        return products;
    }
    
    /**
     * Gets product by ID
     */
    public Product getProductById(int productId) {
        String sql = "SELECT * FROM PRODUCTS WHERE PRODUCT_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting product by ID: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Gets products by category
     */
    public ArrayList<Product> getProductsByCategory(String category) {
        ArrayList<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTS WHERE CATEGORY = ? AND IS_AVAILABLE = true ORDER BY PRODUCT_NAME";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting products by category: " + e.getMessage());
        }
        return products;
    }
    
    /**
     * Gets products by style
     */
    public ArrayList<Product> getProductsByStyle(String style) {
        ArrayList<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTS WHERE STYLE = ? AND IS_AVAILABLE = true ORDER BY PRODUCT_NAME";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, style);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting products by style: " + e.getMessage());
        }
        return products;
    }
    
    /**
     * Searches products by keyword
     */
    public ArrayList<Product> searchProducts(String keyword) {
        ArrayList<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTS WHERE " +
                    "(LOWER(PRODUCT_NAME) LIKE ? OR LOWER(BRAND) LIKE ? OR LOWER(DESCRIPTION) LIKE ?) " +
                    "AND IS_AVAILABLE = true ORDER BY PRODUCT_NAME";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String pattern = "%" + keyword.toLowerCase() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching products: " + e.getMessage());
        }
        return products;
    }
    
    /**
     * Filters products by multiple criteria
     */
    public ArrayList<Product> filterProducts(String category, String style, String brand, 
                                            String size, String color, double minPrice, double maxPrice) {
        ArrayList<Product> products = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM PRODUCTS WHERE IS_AVAILABLE = true");
        ArrayList<Object> params = new ArrayList<>();
        
        if (category != null && !category.isEmpty()) {
            sql.append(" AND CATEGORY = ?");
            params.add(category);
        }
        if (style != null && !style.isEmpty()) {
            sql.append(" AND STYLE = ?");
            params.add(style);
        }
        if (brand != null && !brand.isEmpty()) {
            sql.append(" AND BRAND = ?");
            params.add(brand);
        }
        if (size != null && !size.isEmpty()) {
            sql.append(" AND SIZE = ?");
            params.add(size);
        }
        if (color != null && !color.isEmpty()) {
            sql.append(" AND COLOR = ?");
            params.add(color);
        }
        if (minPrice >= 0) {
            sql.append(" AND PRICE >= ?");
            params.add(minPrice);
        }
        if (maxPrice > 0 && maxPrice != Double.MAX_VALUE) {
            sql.append(" AND PRICE <= ?");
            params.add(maxPrice);
        }
        
        sql.append(" ORDER BY PRODUCT_NAME");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error filtering products: " + e.getMessage());
        }
        return products;
    }
    
    /**
     * Gets all unique brands
     */
    public ArrayList<String> getAllBrands() {
        ArrayList<String> brands = new ArrayList<>();
        String sql = "SELECT DISTINCT BRAND FROM PRODUCTS WHERE IS_AVAILABLE = true ORDER BY BRAND";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                brands.add(rs.getString("BRAND"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting brands: " + e.getMessage());
        }
        return brands;
    }
    
    /**
     * Gets all unique sizes
     */
    public ArrayList<String> getAllSizes() {
        ArrayList<String> sizes = new ArrayList<>();
        String sql = "SELECT DISTINCT SIZE FROM PRODUCTS WHERE IS_AVAILABLE = true ORDER BY SIZE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                sizes.add(rs.getString("SIZE"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting sizes: " + e.getMessage());
        }
        return sizes;
    }
    
    /**
     * Gets all unique colors
     */
    public ArrayList<String> getAllColors() {
        ArrayList<String> colors = new ArrayList<>();
        String sql = "SELECT DISTINCT COLOR FROM PRODUCTS WHERE IS_AVAILABLE = true ORDER BY COLOR";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                colors.add(rs.getString("COLOR"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting colors: " + e.getMessage());
        }
        return colors;
    }
    
    /**
     * Updates product stock quantity
     */
    public boolean updateStock(int productId, int quantity) {
        String sql = "UPDATE PRODUCTS SET STOCK_QUANTITY = ? WHERE PRODUCT_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, productId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Decreases product stock
     */
    public boolean decreaseStock(int productId, int quantity) {
        String sql = "UPDATE PRODUCTS SET STOCK_QUANTITY = STOCK_QUANTITY - ? WHERE PRODUCT_ID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, productId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error decreasing stock: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Maps ResultSet to Product object
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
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
        return product;
    }
    
    
    
}