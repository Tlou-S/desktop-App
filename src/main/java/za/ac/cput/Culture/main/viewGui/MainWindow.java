package za.ac.cput.culture.main.viewGui;


import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import za.ac.cput.culture.main.Database.Database;
import za.ac.cput.culture.main.model.CartItem;
import za.ac.cput.culture.main.model.Product;
import za.ac.cput.culture.main.model.User;

/**
 * Main application window for 4DE CULTURE App
 */
public class MainWindow extends JFrame {
    private User currentUser;
    private Database dbManager;
    private JLabel cartLabel;  // displays the cart count
    private int cartCount = 0; // tracks number of products in cart

    
    // UI Components
    private JPanel mainPanel;
    private JPanel topPanel;
    private JPanel centerPanel;
    private JPanel bottomPanel;
    
    // Navigation components
    private JButton homeButton;
    private JButton casualButton;
    private JButton formalButton;
    private JButton athleticButton;
    private JButton cartButton;
    private JButton profileButton;
    private JButton logoutButton;
    
    // Search components
    private JTextField searchField;
    private JButton searchButton;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> brandFilter;
    private JComboBox<String> sizeFilter;
    
    // Product display
    private JPanel productPanel;
    private JScrollPane productScrollPane;
    private JLabel welcomeLabel;
    private JLabel cartCountLabel;
    
    // Current view state
    private String currentView = "home";
    
    public MainWindow(User user) {
        this.currentUser = user;
        this.dbManager = Database.getInstance();
        
        initComponents();
        setupWindow();
        loadHomeView();
    }
    
    // Default constructor
    public MainWindow() {
       
        throw new IllegalStateException("MainWindow requires a User parameter. Use MainWindow(User user) constructor.");
    }
    
    private void initComponents() {
        // Initialize main panels
        mainPanel = new JPanel(new BorderLayout());
        topPanel = new JPanel(new BorderLayout());
        centerPanel = new JPanel(new BorderLayout());
        bottomPanel = new JPanel(new FlowLayout());
        
        // Initialize navigation buttons
        homeButton = new JButton("Home");
        casualButton = new JButton("Casual");
        formalButton = new JButton("Formal");
        athleticButton = new JButton("Athletic");
        cartButton = new JButton("Cart (0)");
        profileButton = new JButton("Profile");
        logoutButton = new JButton("Logout");
        
        // Style navigation buttons
        styleButton(homeButton, new Color(153, 153, 153));
        styleButton(casualButton, new Color(153, 153, 153));
        styleButton(formalButton, new Color(153, 153, 153));
        styleButton(athleticButton, new Color(153, 153, 153));
        styleButton(cartButton, new Color(153, 153, 153));
        styleButton(profileButton, new Color(153, 153, 153));
        styleButton(logoutButton, new Color(204, 51, 51));
        
        // Initialize search components
        searchField = new JTextField(20);
        searchButton = new JButton("Search");
        categoryFilter = new JComboBox<>(new String[]{"All Categories", "Men", "Women"});
        brandFilter = new JComboBox<>(new String[]{"All Brands"});
        sizeFilter = new JComboBox<>(new String[]{"All Sizes", "XS", "S", "M", "L", "XL", "XXL"});
        
        // Initialize product display
        productPanel = new JPanel();
        productPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        productPanel.setLayout(new BoxLayout(productPanel, BoxLayout.Y_AXIS));
        productScrollPane = new JScrollPane(productPanel);
        productScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        productScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        // Initialize labels
        welcomeLabel = new JLabel("Welcome, " + currentUser.getFullName() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(new Color(51, 51, 255));
        
        cartCountLabel = new JLabel();
        updateCartCount();
        
        // Add action listeners
        setupActionListeners();
        
        // Populate brand filter
        populateBrandFilter();
    }
    
    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(100, 35));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
    }
    
    private void setupActionListeners() {
        homeButton.addActionListener(e -> loadHomeView());
        casualButton.addActionListener(e -> loadStyleView("casual"));
        formalButton.addActionListener(e -> loadStyleView("formal"));
        athleticButton.addActionListener(e -> loadStyleView("athletic"));
        cartButton.addActionListener(e -> loadCartView());
        profileButton.addActionListener(e -> loadProfileView());
        logoutButton.addActionListener(e -> logout());
        
        searchButton.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());
        
        categoryFilter.addActionListener(e -> applyFilters());
        brandFilter.addActionListener(e -> applyFilters());
        sizeFilter.addActionListener(e -> applyFilters());
    }
    
    private void setupWindow() {
        setTitle("Varsity Fashion App - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        // Setup top panel
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navPanel.add(homeButton);
        navPanel.add(casualButton);
        navPanel.add(formalButton);
        navPanel.add(athleticButton);
        navPanel.add(cartButton);
        
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.add(welcomeLabel);
        userPanel.add(profileButton);
        userPanel.add(logoutButton);
        
        topPanel.add(navPanel, BorderLayout.WEST);
        topPanel.add(userPanel, BorderLayout.EAST);
        topPanel.setBorder(BorderFactory.createEtchedBorder());
        
        // Setup search panel
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(Box.createHorizontalStrut(20));
        searchPanel.add(new JLabel("Category:"));
        searchPanel.add(categoryFilter);
        searchPanel.add(new JLabel("Brand:"));
        searchPanel.add(brandFilter);
        searchPanel.add(new JLabel("Size:"));
        searchPanel.add(sizeFilter);
        
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(productScrollPane, BorderLayout.CENTER);
        
        // Setup main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        setLocationRelativeTo(null);
    }
    
    private void populateBrandFilter() {
        brandFilter.removeAllItems();
        brandFilter.addItem("All Brands");
        
        ArrayList<Product> allProducts = dbManager.getAllProducts();
        allProducts.stream()
                .map(Product::getBrand)
                .distinct()
                .sorted()
                .forEach(brandFilter::addItem);
    }
    
    private void loadHomeView() {
        currentView = "home";
        productPanel.removeAll();
        


        
        // Welcome section
        // Welcome section
JPanel welcomePanel = createRoundedPanel(new Color(240, 240, 240), 20, 20); // Rounded panel with light background
welcomePanel.setLayout(new BorderLayout());
welcomePanel.setBorder(BorderFactory.createTitledBorder("Welcome to Varsity Fashion"));

// Inner panel to center content vertically and horizontally
JPanel centerContent = new JPanel(new GridBagLayout());
centerContent.setOpaque(false); // transparent to show the rounded panel background

JLabel introLabel = new JLabel("<html><center>" +
        "Find stylish, comfortable, and affordable outfits perfect for varsity students!<br>" +
        "Browse by style category or search for specific items." +
        "</center></html>");
introLabel.setHorizontalAlignment(SwingConstants.CENTER);
introLabel.setFont(new Font("Arial", Font.PLAIN, 14));

centerContent.add(introLabel);

// Add the centered content to the welcomePanel
welcomePanel.add(centerContent, BorderLayout.CENTER);

welcomePanel.setMaximumSize(new Dimension(800, 150)); // Adjust width/height of the welcome card
productPanel.add(welcomePanel);
productPanel.add(Box.createVerticalStrut(20));

// --- BEGIN: Featured Products Panel ---
JPanel featuredPanel = new JPanel(new GridLayout(0, 3, 20, 20)); // spacing between cards
featuredPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
featuredPanel.setBackground(Color.WHITE);
featuredPanel.setBorder(BorderFactory.createTitledBorder("Featured Products"));



productPanel.add(featuredPanel);
// --- END: Featured Products Panel ---

refreshProductDisplay();

        
        // Show trending/featured products
       
        featuredPanel.setLayout(new GridLayout(0, 3, 15, 15)); // 3 cards per row
featuredPanel.setBackground(Color.WHITE);

        featuredPanel.setBorder(BorderFactory.createTitledBorder("Featured Products"));
        
        ArrayList<Product> allProducts = dbManager.getAllProducts();
        for (Product product : allProducts) {
    featuredPanel.add(createProductCard(product));


        }
        
        productPanel.add(featuredPanel);
        refreshProductDisplay();
    }
    
    private void loadStyleView(String style) {
        currentView = style;
        productPanel.removeAll();
        
        JPanel stylePanel = new JPanel();
        
      

        stylePanel.setLayout(new GridLayout(0, 3, 15, 15)); // 3 cards per row
stylePanel.setBackground(Color.WHITE);

        stylePanel.setBorder(BorderFactory.createTitledBorder(
                style.substring(0, 1).toUpperCase() + style.substring(1) + " Wear"));
        
        ArrayList<Product> products = dbManager.getProductsByStyle(style);
        
        if (products.isEmpty()) {
            JLabel noProductsLabel = new JLabel("No products found in this category");
            noProductsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            stylePanel.add(noProductsLabel);
        } else {
            for (Product product : products) {
                stylePanel.add(createProductCard(product));
            }
        }
        
        productPanel.add(stylePanel);
        refreshProductDisplay();
    }
    
 
    


    
    private void addToCart(Product product) {
        if (product.getStockQuantity() <= 0) {
            JOptionPane.showMessageDialog(this, "Product is out of stock!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        dbManager.addToCart(currentUser.getUserId(), product, 1);
        updateCartCount();
        JOptionPane.showMessageDialog(this, product.getName() + " added to cart!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    private JPanel createProductCard(Product product) {
    // Rounded light gray card
    JPanel card = createRoundedPanel(new Color(240, 240, 240), 20, 20);
    card.setLayout(new BorderLayout());
    card.setPreferredSize(new Dimension(250, 350));
    card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // --- IMAGE SECTION ---
    JLabel imageLabel = new JLabel();
    imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
    imageLabel.setVerticalAlignment(SwingConstants.CENTER);

    String imagePath = "/images/" + product.getImageName();
    URL imgUrl = getClass().getResource(imagePath);

    if (imgUrl != null) {
        ImageIcon imageIcon = new ImageIcon(imgUrl);
        Image img = imageIcon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
        imageLabel.setIcon(new ImageIcon(img));
    } else {
        imageLabel.setText("No Image");
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
    }

    card.add(imageLabel, BorderLayout.NORTH);

    // --- INFO SECTION ---
    JPanel infoPanel = new JPanel();
    infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
    infoPanel.setOpaque(false);
    infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));

    JLabel nameLabel = new JLabel("<html><b>" + product.getName() + "</b></html>");
    nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
    nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel descLabel = new JLabel("<html><div style='text-align:center;'>" 
        + product.getDescription() + "</div></html>");
    descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    infoPanel.add(nameLabel);
    infoPanel.add(Box.createVerticalStrut(5));
    infoPanel.add(descLabel);

    card.add(infoPanel, BorderLayout.CENTER);

    // --- PRICE + BUTTON SECTION ---
    JPanel bottomPanel = new JPanel();
    bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
    bottomPanel.setOpaque(false);
    bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));

    JLabel priceLabel = new JLabel("R " + String.format("%.2f", product.getPrice()));
    priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
    priceLabel.setForeground(new Color(0, 102, 51));
    priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JButton addToCartButton = new JButton("Add to Cart");
    addToCartButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    addToCartButton.setFocusPainted(false);
    addToCartButton.setBackground(new Color(0, 102, 204));
    addToCartButton.setForeground(Color.BLACK);
    addToCartButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    addToCartButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    
    addToCartButton.addMouseListener(new java.awt.event.MouseAdapter() {
    @Override
    public void mouseEntered(java.awt.event.MouseEvent e) {
        addToCartButton.setBackground(new Color(0, 80, 180));
    }
    @Override
    public void mouseExited(java.awt.event.MouseEvent e) {
        addToCartButton.setBackground(new Color(0, 102, 204));
    }
});

    // Add click behavior
    addToCartButton.addActionListener(e -> {
        Database db = Database.getInstance();
        db.addToCart(currentUser.getUserId(), product, 1);
        JOptionPane.showMessageDialog(null,
                product.getName() + " added to cart!",
                "Cart Updated",
                JOptionPane.INFORMATION_MESSAGE);
    });

    bottomPanel.add(priceLabel);
    bottomPanel.add(Box.createVerticalStrut(8));
    bottomPanel.add(addToCartButton);

    card.add(bottomPanel, BorderLayout.SOUTH);

    return card;
}


    private void updateCartCount() {
        ArrayList<CartItem> cartItems = dbManager.getCartItems(currentUser.getUserId());
        int totalItems = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
        cartButton.setText("Cart (" + totalItems + ")");
    }
    
    private void loadCartView() {
        CartWindow cartWindow = new CartWindow(this, currentUser);
        cartWindow.setVisible(true);
    }
    
    private void loadProfileView() {
        ProfileWindow profileWindow = new ProfileWindow(this, currentUser);
        profileWindow.setVisible(true);
    }
    
    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search term", "Search", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        currentView = "search";
        productPanel.removeAll();
        
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Results for: " + searchTerm));
        
        ArrayList<Product> results = dbManager.searchProducts(searchTerm);
        
        if (results.isEmpty()) {
            JLabel noResultsLabel = new JLabel("No products found matching your search");
            noResultsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            searchPanel.add(noResultsLabel);
        } else {
            for (Product product : results) {
                searchPanel.add(createProductCard(product));
            }
        }
        
        productPanel.add(searchPanel);
        refreshProductDisplay();
    }
    
    private void applyFilters() {
        if ("home".equals(currentView)) return;
        
        String category = (String) categoryFilter.getSelectedItem();
        String brand = (String) brandFilter.getSelectedItem();
        String size = (String) sizeFilter.getSelectedItem();
        
        if ("All Categories".equals(category)) category = null;
        if ("All Brands".equals(brand)) brand = null;
        if ("All Sizes".equals(size)) size = null;
        
        ArrayList<Product> filteredProducts = dbManager.filterProducts(
                category, null, brand, size, null, 0, Double.MAX_VALUE);
        
        productPanel.removeAll();
        
        JPanel filteredPanel = new JPanel();
        filteredPanel.setLayout(new BoxLayout(filteredPanel, BoxLayout.Y_AXIS));
        filteredPanel.setBorder(BorderFactory.createTitledBorder("Filtered Results"));
        
        if (filteredProducts.isEmpty()) {
            JLabel noResultsLabel = new JLabel("No products match the selected filters");
            noResultsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            filteredPanel.add(noResultsLabel);
        } else {
            for (Product product : filteredProducts) {
                filteredPanel.add(createProductCard(product));
            }
        }
        
        productPanel.add(filteredPanel);
        refreshProductDisplay();
    }
    
    private void refreshProductDisplay() {
        productPanel.revalidate();
        productPanel.repaint();
    }
    
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", 
                "Logout", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            new LoginWindow().setVisible(true);
            this.dispose();
        }
    }
    
    public void refreshCart() {
        updateCartCount();
    }
    
    private JPanel createRoundedPanel(Color bgColor, int arcWidth, int arcHeight) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arcWidth, arcHeight);
            }
        };
    }
}