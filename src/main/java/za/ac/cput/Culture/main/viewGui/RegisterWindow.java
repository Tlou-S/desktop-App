package za.ac.cput.culture.main.viewGui;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import za.ac.cput.culture.main.Database.Database;
import za.ac.cput.culture.main.model.User;

/**
 * Registration window for new users
 */
public class RegisterWindow extends JFrame {
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JComboBox<String> preferredSizeCombo;
    private JComboBox<String> preferredStyleCombo;
    private JButton registerButton;
    private JButton backButton;
    private JLabel messageLabel;
    
    private Database dbManager;
    private LoginWindow parentWindow;
    
    public RegisterWindow(LoginWindow parent) {
        this.parentWindow = parent;
        dbManager = Database.getInstance();
        initComponents();
        setupWindow();
    }
    
    private void initComponents() {
        // Initialize form fields
        usernameField = new JTextField(20);
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        
        // Initialize combo boxes
        preferredSizeCombo = new JComboBox<>(new String[]{
            "Select Size", "XS", "S", "M", "L", "XL", "XXL"
        });
        
        preferredStyleCombo = new JComboBox<>(new String[]{
            "Select Style", "casual", "formal", "athletic"
        });
        
        // Initialize buttons
        registerButton = new JButton("Register");
        backButton = new JButton("Back to Login");
        messageLabel = new JLabel("", SwingConstants.CENTER);
        
        // Style components
        registerButton.setBackground(new Color(102, 204, 102));
        registerButton.setForeground(Color.BLUE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        backButton.setBackground(new Color(153, 153, 153));
        backButton.setForeground(Color.BLUE);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        messageLabel.setForeground(Color.RED);
        
        // Add action listeners
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRegistration();
            }
        });
        
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goBackToLogin();
            }
        });
    }
    
    private void setupWindow() {
        setTitle("Varsity Fashion App - Register");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        
        // Create layout
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        mainPanel.setBackground(Color.WHITE);
        
        // Title
        JLabel titleLabel = new JLabel("CREATE ACCOUNT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 255));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Form fields
        addFormField(formPanel, gbc, 0, "First Name:", firstNameField);
        addFormField(formPanel, gbc, 1, "Last Name:", lastNameField);
        addFormField(formPanel, gbc, 2, "Username:", usernameField);
        addFormField(formPanel, gbc, 3, "Email:", emailField);
        addFormField(formPanel, gbc, 4, "Password:", passwordField);
        addFormField(formPanel, gbc, 5, "Confirm Password:", confirmPasswordField);
        addFormField(formPanel, gbc, 6, "Preferred Size:", preferredSizeCombo);
        addFormField(formPanel, gbc, 7, "Preferred Style:", preferredStyleCombo);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        
        // Message panel
        JPanel messagePanel = new JPanel(new FlowLayout());
        messagePanel.setBackground(Color.WHITE);
        messagePanel.add(messageLabel);
        
        // Add components to main panel
        mainPanel.add(titleLabel);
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
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        
        gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.EAST;
        panel.add(label, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        panel.add(field, gbc);
    }
    
    private void performRegistration() {
        // Get field values
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String preferredSize = (String) preferredSizeCombo.getSelectedItem();
        String preferredStyle = (String) preferredStyleCombo.getSelectedItem();
        
        // Validation
        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || 
            email.isEmpty() || password.isEmpty()) {
            showMessage("Please fill in all required fields");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match");
            confirmPasswordField.setText("");
            passwordField.requestFocus();
            return;
        }
        
        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters long");
            return;
        }
        
        if (!email.contains("@") || !email.contains(".")) {
            showMessage("Please enter a valid email address");
            return;
        }
        
        if (dbManager.isUsernameExists(username)) {
            showMessage("Username already exists");
            usernameField.requestFocus();
            return;
        }
        
        if (dbManager.isEmailExists(email)) {
            showMessage("Email already exists");
            emailField.requestFocus();
            return;
        }
        
        // Create user
        User newUser = dbManager.addUser(username, email, password, firstName, lastName);
        
        // Set preferences if selected
        if (!"Select Size".equals(preferredSize)) {
            newUser.setPreferredSize(preferredSize);
        }
        if (!"Select Style".equals(preferredStyle)) {
            newUser.setPreferredStyle(preferredStyle);
        }
        
        showMessage("Registration successful! You can now login.");
        
        // Clear form and go back to login after 2 seconds
        Timer timer = new Timer(2000, e -> goBackToLogin());
        timer.setRepeats(false);
        timer.start();
    }
    
    private void goBackToLogin() {
        parentWindow.showLoginWindow();
        this.dispose();
    }
    
    private void showMessage(String message) {
        messageLabel.setText(message);
        // Clear message after 4 seconds
        Timer timer = new Timer(4000, e -> messageLabel.setText(""));
        timer.setRepeats(false);
        timer.start();
    }
    
    }



    