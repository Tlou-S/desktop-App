package za.ac.cput.culture.main.Database;


import java.util.*;
import java.util.stream.Collectors;
import za.ac.cput.culture.main.model.*;


/**
 * Simple database manager using ArrayLists to simulate database operations
 */
public class Database {
    private static Database instance;
    
    // Simulated database tables
    private ArrayList<User> users;
    private ArrayList<Product> products;
    private ArrayList<CartItem> cartItems;
    
    // ID generators
    private int nextUserId = 1;
    private int nextProductId = 1;
    private int nextCartItemId = 1;
    
    private Database() {
        users = new ArrayList<>();
        products = new ArrayList<>();
        cartItems = new ArrayList<>();
        initializeData();
    }
    
    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }
    
    private void initializeData() {
        // Add sample users
        addUser("student1", "student1@varsity.edu", "password123", "John", "Doe");
        addUser("student2", "student2@varsity.edu", "password456", "Jane", "Smith");
        
        // Add sample products
        addSampleProducts();
    }
    
    private void addSampleProducts() {
    // Casual wear
    Product p1 = addProduct("Nike round neck", "Comfortable cotton t-shirt perfect for daily wear",
            149.99, "BasicWear", "Men", "casual", "M", "Blue", "Cotton", 50);
    p1.setImageName("Nike5.jpg");  // 👈 image in resources/images folder

    Product p2 = addProduct("Denim Jeans", "Classic blue denim jeans with modern fit",
            399.99, "DenimCo", "Men", "casual", "32", "Blue", "Denim", 30);
    p2.setImageName("Denim2.jpg");

    Product p3 = addProduct("Hoodie", "Warm and comfortable hoodie for cold days",
            299.99, "ComfortWear", "Women", "casual", "S", "Gray", "Cotton", 25);
    p3.setImageName("Hoodie4.jpg");

    Product p4 = addProduct("Sneakers", "Trendy sneakers for everyday comfort",
            599.99, "SportyFeet", "Women", "casual", "7", "White", "Synthetic", 40);
    p4.setImageName("Sneakers6.jpeg");

    Product p5 = addProduct("Dress Shirt", "Professional dress shirt for formal occasions",
            249.99, "FormalWear", "Men", "formal", "L", "White", "Cotton", 20);
    p5.setImageName("Dress3.jpeg");

    Product p6 = addProduct("Blazer", "Elegant blazer perfect for presentations",
            799.99, "ClassicStyle", "Women", "formal", "M", "Black", "Wool", 15);
    p6.setImageName("Blazer1.jpeg");
    
Product p7 = addProduct("Tote Bag", "Basic Tote Bag",
        89.99, "BasicWear", "Women", "casual", "32", "White", "Cotton", 30);
p7.setImageName("Tote_bag.jpg");

// Product 8
Product p8 = addProduct("Laptop Bag", "Basic Black Laptop Backpack",
        499.99, "All Brands", "Men", "casual", "M", "Black", "Denim", 30);
p8.setImageName("Backpack.jpg");

// Product 9
Product p9 = addProduct("Floral Dress", "A light and breezy floral dress perfect for sunny days and casual outings",
        299.99, "ClassicStyle", "Women", "casual", "32", "Blue", "Cotton", 30);
p9.setImageName("Dress.jpeg");

// Product 10
Product p10 = addProduct("Crop Top", "Trendy cotton crop top designed for everyday comfort and effortless style",
        99.99, "SportyFeet", "Women", "Athletic", "28", "Black", "Cotton", 30);
p10.setImageName("Crop_top.jpg");

// Product 11
Product p11 = addProduct("Mini Skirt", "Stylish mini skirt perfect for casual outings and everyday wear",
        199.99, "SportyFeet", "Women", "Athletic", "32", "Black", "Cotton", 30);
p11.setImageName("Skirt.jpg");

// Product 12
Product p12 = addProduct("Puffer Jacket", "Warm and lightweight puffer jacket perfect for chilly days",
        499.99, "ComfortWear", "Men", "casual", "M", "Black", "Polyester", 30);
p12.setImageName("Puffer.jpeg");

}

    
    // User operations
    public User addUser(String username, String email, String password, String firstName, String lastName) {
        User user = new User(username, email, password, firstName, lastName);
        user.setUserId(nextUserId++);
        users.add(user);
        return user;
    }
    
    public User authenticateUser(String username, String password) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }
    
    public User getUserById(int userId) {
        return users.stream()
                .filter(u -> u.getUserId() == userId)
                .findFirst()
                .orElse(null);
    }
    
    public boolean isUsernameExists(String username) {
        return users.stream().anyMatch(u -> u.getUsername().equals(username));
    }
    
    public boolean isEmailExists(String email) {
        return users.stream().anyMatch(u -> u.getEmail().equals(email));
    }
    
    // Product operations
    public Product addProduct(String name, String description, double price, String brand, 
                            String category, String style, String size, String color, 
                            String material, int stock) {
        Product product = new Product(name, description, price, brand, category, style, size, color);
        product.setProductId(nextProductId++);
        product.setMaterial(material);
        product.setStockQuantity(stock);
        products.add(product);
        return product;
    }
    
    public ArrayList<Product> getAllProducts() {
        return new ArrayList<>(products);
    }
    
    public ArrayList<Product> getProductsByCategory(String category) {
        return products.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toCollection(ArrayList::new));
    }
    
    public ArrayList<Product> getProductsByStyle(String style) {
        return products.stream()
                .filter(p -> p.getStyle().equalsIgnoreCase(style))
                .collect(Collectors.toCollection(ArrayList::new));
    }
    
    public ArrayList<Product> searchProducts(String searchTerm) {
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                           p.getBrand().toLowerCase().contains(searchTerm.toLowerCase()) ||
                           p.getDescription().toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(Collectors.toCollection(ArrayList::new));
    }
    
    public ArrayList<Product> filterProducts(String category, String style, String brand, 
                                           String size, String color, double minPrice, double maxPrice) {
        return products.stream()
                .filter(p -> (category == null || category.isEmpty() || p.getCategory().equalsIgnoreCase(category)))
                .filter(p -> (style == null || style.isEmpty() || p.getStyle().equalsIgnoreCase(style)))
                .filter(p -> (brand == null || brand.isEmpty() || p.getBrand().equalsIgnoreCase(brand)))
                .filter(p -> (size == null || size.isEmpty() || p.getSize().equalsIgnoreCase(size)))
                .filter(p -> (color == null || color.isEmpty() || p.getColor().equalsIgnoreCase(color)))
                .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                .collect(Collectors.toCollection(ArrayList::new));
    }
    
    // Cart operations
    public CartItem addToCart(int userId, Product product, int quantity) {
        // Check if item already exists in cart
        CartItem existingItem = cartItems.stream()
                .filter(ci -> ci.getUserId() == userId && 
                            ci.getProduct().getProductId() == product.getProductId())
                .findFirst()
                .orElse(null);
        
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            return existingItem;
        } else {
            CartItem cartItem = new CartItem(userId, product, quantity);
            cartItem.setCartItemId(nextCartItemId++);
            cartItems.add(cartItem);
            return cartItem;
        }
    }
    
    public ArrayList<CartItem> getCartItems(int userId) {
        return cartItems.stream()
                .filter(ci -> ci.getUserId() == userId)
                .collect(Collectors.toCollection(ArrayList::new));
    }
    
    public void removeFromCart(int cartItemId) {
        cartItems.removeIf(ci -> ci.getCartItemId() == cartItemId);
    }
    
    public void clearCart(int userId) {
        cartItems.removeIf(ci -> ci.getUserId() == userId);
    }
    
    public double getCartTotal(int userId) {
        return cartItems.stream()
                .filter(ci -> ci.getUserId() == userId)
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }
}