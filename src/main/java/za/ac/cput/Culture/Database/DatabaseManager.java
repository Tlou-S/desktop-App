package za.ac.cput.culture.main.Database;


import java.util.ArrayList;
import za.ac.cput.culture.main.model.*;

/**
 * Database Manager - Central coordinator
 * Uses all DAO classes to provide unified database access
 * This is the ONLY class that should be called from UI/View classes
 */
public class DatabaseManager {
    
    private static DatabaseManager instance;
    
    // DAO instances
    private CustomerDAO customerDAO;
    private ProductDAO productDAO;
    private CartDAO cartDAO;
    private OrderDAO orderDAO;
    
    private DatabaseManager() {
        // Verify database connection
        if (!DatabaseConnection.testConnection()) {
            throw new RuntimeException("Database connection failed");
        }
        
        // Verify tables exist
        if (!DatabaseConnection.verifyTables()) {
            throw new RuntimeException("Required tables not found. Create tables in Services tab first.");
        }
        
        // Initialize DAOs
        customerDAO = new CustomerDAO();
        productDAO = new ProductDAO();
        cartDAO = new CartDAO();
        orderDAO = new OrderDAO();
        
        System.out.println("✓ DatabaseManager initialized successfully\n");
    }
    
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    // ==================== CUSTOMER OPERATIONS ====================
    
    public User addUser(String username, String email, String password, String firstName, String lastName) {
        return customerDAO.addCustomer(username, email, password, firstName, lastName);
    }
    
    public User authenticateUser(String username, String password) {
        return customerDAO.authenticateCustomer(username, password);
    }
    
    public User getUserById(int userId) {
        return customerDAO.getCustomerById(userId);
    }
    
    public boolean isUsernameExists(String username) {
        return customerDAO.usernameExists(username);
    }
    
    public boolean isEmailExists(String email) {
        return customerDAO.emailExists(email);
    }
    
    public boolean updateUser(User user) {
        return customerDAO.updateCustomer(user);
    }
    
    public boolean updatePassword(int userId, String newPassword) {
        return customerDAO.updatePassword(userId, newPassword);
    }
    
    // ==================== PRODUCT OPERATIONS ====================
    
    public ArrayList<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }
    
    public Product getProductById(int productId) {
        return productDAO.getProductById(productId);
    }
    
    public ArrayList<Product> getProductsByCategory(String category) {
        return productDAO.getProductsByCategory(category);
    }
    
    public ArrayList<Product> getProductsByStyle(String style) {
        return productDAO.getProductsByStyle(style);
    }
    
    public ArrayList<Product> searchProducts(String keyword) {
        return productDAO.searchProducts(keyword);
    }
    
    public ArrayList<Product> filterProducts(String category, String style, String brand, 
                                            String size, String color, double minPrice, double maxPrice) {
        return productDAO.filterProducts(category, style, brand, size, color, minPrice, maxPrice);
    }
    
    public ArrayList<String> getAllBrands() {
        return productDAO.getAllBrands();
    }
    
    public ArrayList<String> getAllSizes() {
        return productDAO.getAllSizes();
    }
    
    public ArrayList<String> getAllColors() {
        return productDAO.getAllColors();
    }
    
    // ==================== CART OPERATIONS ====================
    
    public CartItem addToCart(int userId, Product product, int quantity) {
        return cartDAO.addToCart(userId, product.getProductId(), quantity);
    }
    
    public ArrayList<CartItem> getCartItems(int userId) {
        return cartDAO.getCartItems(userId);
    }
    
    public boolean updateCartItemQuantity(int cartId, int quantity) {
        return cartDAO.updateCartItemQuantity(cartId, quantity);
    }
    
    public boolean removeFromCart(int cartId) {
        return cartDAO.removeFromCart(cartId);
    }
    
    public boolean clearCart(int userId) {
        return cartDAO.clearCart(userId);
    }
    
    public double getCartTotal(int userId) {
        return cartDAO.getCartTotal(userId);
    }
    
    public int getCartItemCount(int userId) {
        return cartDAO.getCartItemCount(userId);
    }
    
    // ==================== ORDER OPERATIONS ====================
    
    public boolean createOrder(int userId, String deliveryAddress) {
        return orderDAO.createOrder(userId, deliveryAddress);
    }
    
    public boolean updateOrderStatus(int orderId, String status) {
        return orderDAO.updateOrderStatus(orderId, status);
    }
    
    public boolean cancelOrder(int orderId) {
        return orderDAO.cancelOrder(orderId);
    }
    
    public int getCustomerOrderCount(int userId) {
        return orderDAO.getCustomerOrderCount(userId);
    }
    
    // ==================== UTILITY METHODS ====================
    
    public boolean testDatabase() {
        return DatabaseConnection.testConnection();
    }
    
    public void closeConnection() {
        DatabaseConnection.closeConnection();
    }
}