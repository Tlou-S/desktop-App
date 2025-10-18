package za.ac.cput.culture.main.viewGui;



import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import za.ac.cput.culture.main.Database.Database;
import za.ac.cput.culture.main.model.User;

/**
 * Login window for the Varsity Fashion App
 */
public class LoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel titleLabel;
    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel messageLabel;
    
    private Database dbManager;
    
    public LoginWindow() {
        dbManager = Database.getInstance();
        initComponents();
        setupWindow();
    }
    
    private void initComponents() {
        // Initialize components
        titleLabel = new JLabel("4DE CULTURE", SwingConstants.CENTER);
        usernameLabel = new JLabel("Username:");
        passwordLabel = new JLabel("Password:");
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        messageLabel = new JLabel("", SwingConstants.CENTER);
        
        // Style components
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(51, 51, 255));
        
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        loginButton.setBackground(new Color(128, 128, 128));
        loginButton.setForeground(Color.BLUE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        registerButton.setBackground(new Color(128, 128, 128));
        registerButton.setForeground(Color.BLUE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        messageLabel.setForeground(Color.RED);
        
        // Add action listeners
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegisterWindow();
            }
        });
        
        // Allow Enter key to trigger login
        getRootPane().setDefaultButton(loginButton);
    }
    
    private void setupWindow() {
        setTitle("4DE CULTURE - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // Create layout
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        mainPanel.setBackground(Color.WHITE);
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout());
        titlePanel.setBackground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Username row
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(usernameLabel, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameField, gbc);
        
        // Password row
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(passwordField, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        // Message panel
        JPanel messagePanel = new JPanel(new FlowLayout());
        messagePanel.setBackground(Color.WHITE);
        messagePanel.add(messageLabel);
        
        // Add components to main panel
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(titlePanel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(buttonPanel);
        mainPanel.add(messagePanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Set window size and center
        pack();
        setLocationRelativeTo(null);
    }
    
    private void performLogin() {
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());
    
    if (username.isEmpty()) {
        showMessage("Please enter username");
        usernameField.requestFocus();
        return;
    }
    
    if (password.isEmpty()) {
        showMessage("Please enter password");
        passwordField.requestFocus();
        return;
    }
    
    User user = dbManager.authenticateUser(username, password);
    if (user != null) {
        showMessage("Login successful!");
        // Open main application window
        MainWindow mainWindow = new MainWindow(user);
        mainWindow.setVisible(true);
        this.dispose();
    } else {
        showMessage("Invalid username or password");
        passwordField.setText("");
        usernameField.requestFocus();
    }
}
    
    private void openRegisterWindow() {
        RegisterWindow registerWindow = new RegisterWindow(this);
        registerWindow.setVisible(true);
        this.setVisible(false);
    }
    
    private void showMessage(String message) {
        messageLabel.setText(message);
        // Clear message after 3 seconds
        Timer timer = new Timer(3000, e -> messageLabel.setText(""));
        timer.setRepeats(false);
        timer.start();
    }
    
    public void showLoginWindow() {
        this.setVisible(true);
    }
    
    // For testing purposes - you can remove this later
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginWindow().setVisible(true);
        });
    }
}