package za.ac.cput.culture.main.viewGui;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import za.ac.cput.culture.main.Database.Database;
import za.ac.cput.culture.main.model.CartItem;
import za.ac.cput.culture.main.model.Product;
import za.ac.cput.culture.main.model.User;

/**
 * Shopping cart window
 */
public class CartWindow extends JFrame {
    private MainWindow parentWindow;
    private User currentUser;
    private Database dbManager;
    
    private JPanel cartPanel;
    private JScrollPane cartScrollPane;
    private JLabel totalLabel;
    private JButton checkoutButton;
    private JButton clearCartButton;
    private JButton backButton;
    
    private ArrayList<CartItem> cartItems;
    
    public CartWindow(MainWindow parent, User user) {
        this.parentWindow = parent;
        this.currentUser = user;
        this.dbManager = Database.getInstance();
        
        initComponents();
        setupWindow();
        loadCartItems();
    }
    
    private void initComponents() {
        // Initialize components
        cartPanel = new JPanel();
        cartPanel.setLayout(new BoxLayout(cartPanel, BoxLayout.Y_AXIS));
        cartScrollPane = new JScrollPane(cartPanel);
        cartScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        totalLabel = new JLabel("Total: R0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(new Color(0, 0, 0));
        
        checkoutButton = new JButton("Checkout");
        clearCartButton = new JButton("Clear Cart");
        backButton = new JButton("Continue Shopping");
        
        // Style buttons
        checkoutButton.setBackground(new Color(128, 128, 128));
        checkoutButton.setForeground(Color.BLACK);
        checkoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        clearCartButton.setBackground(new Color(128, 128, 128));
        clearCartButton.setForeground(Color.BLACK);
        clearCartButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        backButton.setBackground(new Color(128, 128,128));
        backButton.setForeground(Color.BLACK);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Add action listeners
        checkoutButton.addActionListener(e -> performCheckout());
        clearCartButton.addActionListener(e -> clearCart());
        backButton.addActionListener(e -> this.dispose());
    }
    
    private void setupWindow() {
        setTitle("Shopping Cart - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(parentWindow);
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout());
        JLabel titleLabel = new JLabel("Your Shopping Cart");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 255));
        titlePanel.add(titleLabel);
        
        // Bottom panel with total and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        // Total panel
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(totalLabel);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(backButton);
        buttonPanel.add(clearCartButton);
        buttonPanel.add(checkoutButton);
        
        bottomPanel.add(totalPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add components to frame
        add(titlePanel, BorderLayout.NORTH);
        add(cartScrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadCartItems() {
        cartItems = dbManager.getCartItems(currentUser.getUserId());
        cartPanel.removeAll();
        
        if (cartItems.isEmpty()) {
            JLabel emptyLabel = new JLabel("Your cart is empty");
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 50, 0));
            cartPanel.add(emptyLabel);
            
            checkoutButton.setEnabled(false);
            clearCartButton.setEnabled(false);
        } else {
            checkoutButton.setEnabled(true);
            clearCartButton.setEnabled(true);
            
            for (CartItem item : cartItems) {
                cartPanel.add(createCartItemCard(item));
                cartPanel.add(Box.createVerticalStrut(5));
            }
        }
        
        updateTotal();
        cartPanel.revalidate();
        cartPanel.repaint();
    }
    
    private JPanel createCartItemCard(CartItem item) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createEtchedBorder());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        Product product = item.getProduct();
        
        // Product info panel
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Product name and brand
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel nameLabel = new JLabel(product.getName() + " - " + product.getBrand());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoPanel.add(nameLabel, gbc);
        
        // Product details
        gbc.gridy = 1; gbc.gridwidth = 1;
        infoPanel.add(new JLabel("Size: " + product.getSize()), gbc);
        gbc.gridx = 1;
        infoPanel.add(new JLabel("Color: " + product.getColor()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel priceLabel = new JLabel("Price: " + product.getFormattedPrice());
        priceLabel.setForeground(new Color(0, 128, 0));
        infoPanel.add(priceLabel, gbc);
        
        // Quantity and controls panel
        JPanel quantityPanel = new JPanel(new FlowLayout());
        
        JButton decreaseBtn = new JButton("-");
        decreaseBtn.setPreferredSize(new Dimension(45, 30));
        decreaseBtn.addActionListener(e -> {
            if (item.getQuantity() > 1) {
                item.decreaseQuantity();
                loadCartItems();
                parentWindow.refreshCart();
            }
        });
        
        JLabel quantityLabel = new JLabel(String.valueOf(item.getQuantity()));
        quantityLabel.setFont(new Font("Arial", Font.BOLD, 14));
        quantityLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        
        JButton increaseBtn = new JButton("+");
        increaseBtn.setPreferredSize(new Dimension(45, 30));
        increaseBtn.addActionListener(e -> {
            if (item.getQuantity() < product.getStockQuantity()) {
                item.increaseQuantity();
                loadCartItems();
                parentWindow.refreshCart();
            } else {
                JOptionPane.showMessageDialog(this, "Not enough stock available", 
                        "Stock Limit", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        JButton removeBtn = new JButton("Remove");
        removeBtn.setBackground(new Color(255, 102, 102));
        removeBtn.setForeground(Color.WHITE);
        removeBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Remove " + product.getName() + " from cart?",
                    "Confirm Removal", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                dbManager.removeFromCart(item.getCartItemId());
                loadCartItems();
                parentWindow.refreshCart();
            }
        });
        
        quantityPanel.add(new JLabel("Qty:"));
        quantityPanel.add(decreaseBtn);
        quantityPanel.add(quantityLabel);
        quantityPanel.add(increaseBtn);
        quantityPanel.add(Box.createHorizontalStrut(20));
        quantityPanel.add(removeBtn);
        
        // Subtotal panel
        JPanel subtotalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel subtotalLabel = new JLabel("Subtotal: " + item.getFormattedSubtotal());
        subtotalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        subtotalLabel.setForeground(new Color(0, 128, 0));
        subtotalPanel.add(subtotalLabel);
        
        // Assemble card
        card.add(infoPanel, BorderLayout.WEST);
        card.add(quantityPanel, BorderLayout.CENTER);
        card.add(subtotalPanel, BorderLayout.EAST);
        
        return card;
    }
    
    private void updateTotal() {
        double total = dbManager.getCartTotal(currentUser.getUserId());
        totalLabel.setText(String.format("Total: R%.2f", total));
    }
    
    private void performCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty", "Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Simple checkout simulation
        StringBuilder orderSummary = new StringBuilder();
        orderSummary.append("Order Summary:\n\n");
        
        double total = 0;
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            orderSummary.append(String.format("%s x%d - %s\n", 
                    product.getName(), item.getQuantity(), item.getFormattedSubtotal()));
            total += item.getSubtotal();
        }
        
        double deliveryFee = 50.00;
        double finalTotal = total + deliveryFee;
        
        orderSummary.append(String.format("\nSubtotal: R%.2f\n", total));
        orderSummary.append(String.format("Delivery: R%.2f\n", deliveryFee));
        orderSummary.append(String.format("Total: R%.2f\n\n", finalTotal));
        orderSummary.append("Proceed with checkout?");
        
        int choice = JOptionPane.showConfirmDialog(this, orderSummary.toString(),
                "Checkout Confirmation", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            // Simulate order processing
            processOrder();
        }
    }
    
    private void processOrder() {
        // Simulate order processing with progress dialog
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("Processing order...");
        
        JDialog progressDialog = new JDialog(this, "Processing Order", true);
        progressDialog.add(progressBar);
        progressDialog.setSize(300, 100);
        progressDialog.setLocationRelativeTo(this);
        
        Timer timer = new Timer(50, null);
        timer.addActionListener(new ActionListener() {
            int progress = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                progress += 2;
                progressBar.setValue(progress);
                
                if (progress >= 100) {
                    timer.stop();
                    progressDialog.dispose();
                    
                    // Complete the order
                    completeOrder();
                }
            }
        });
        
        timer.start();
        progressDialog.setVisible(true);
    }
    
    private void completeOrder() {
        // Reduce stock quantities
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
        }
        
        // Clear the cart
        dbManager.clearCart(currentUser.getUserId());
        
        // Show success message
        String orderNumber = "ORD" + System.currentTimeMillis();
        String successMessage = String.format(
                "Order placed successfully!\n\n" +
                "Order Number: %s\n" +
                "Estimated delivery: 3-5 business days\n\n" +
                "You will receive a confirmation email shortly.\n" +
                "Thank you for shopping with Varsity Fashion!",
                orderNumber);
        
        JOptionPane.showMessageDialog(this, successMessage, 
                "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);
        
        // Refresh cart display
        loadCartItems();
        parentWindow.refreshCart();
    }
    
    private void clearCart() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is already empty", 
                    "Clear Cart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear your cart?",
                "Clear Cart", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            dbManager.clearCart(currentUser.getUserId());
            loadCartItems();
            parentWindow.refreshCart();
            JOptionPane.showMessageDialog(this, "Cart cleared successfully", 
                    "Clear Cart", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
