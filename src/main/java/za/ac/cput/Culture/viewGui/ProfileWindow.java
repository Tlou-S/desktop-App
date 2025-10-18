package za.ac.cput.culture.main.viewGui;


import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import za.ac.cput.culture.main.model.User;

/**
 * User profile window for viewing and editing user information
 */
public class ProfileWindow extends JFrame {
    private MainWindow parentWindow;
    private User currentUser;
    
    // Form fields
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea addressArea;
    private JComboBox<String> sizeCombo;
    private JComboBox<String> styleCombo;
    private JTextField brandsField;
    
    // Buttons
    private JButton saveButton;
    private JButton cancelButton;
    private JButton changePasswordButton;
    
    // Labels
    private JLabel messageLabel;
    
    public ProfileWindow(MainWindow parent, User user) {
        this.parentWindow = parent;
        this.currentUser = user;
        
        initComponents();
        setupWindow();
        loadUserData();
    }
    
    private void initComponents() {
        // Initialize form fields
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        usernameField = new JTextField(20);
        emailField = new JTextField(20);
        phoneField = new JTextField(20);
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        
        // Initialize combo boxes
        sizeCombo = new JComboBox<>(new String[]{
            "Not specified", "XS", "S", "M", "L", "XL", "XXL"
        });
        
        styleCombo = new JComboBox<>(new String[]{
            "Not specified", "casual", "formal", "athletic"
        });
        
        brandsField = new JTextField(20);
        
        // Initialize buttons
        saveButton = new JButton("Save Changes");
        cancelButton = new JButton("Cancel");
        changePasswordButton = new JButton("Change Password");
        
        // Style buttons
        saveButton.setBackground(new Color(153, 153, 153));
        saveButton.setForeground(Color.BLACK);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        cancelButton.setBackground(new Color(153, 153, 153));
        cancelButton.setForeground(Color.BLUE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        changePasswordButton.setBackground(new Color(153, 153, 153));
        changePasswordButton.setForeground(Color.BLUE);
        changePasswordButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Message label
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        
        // Add action listeners
        saveButton.addActionListener(e -> saveProfile());
        cancelButton.addActionListener(e -> this.dispose());
        changePasswordButton.addActionListener(e -> changePassword());
    }
    
    private void setupWindow() {
        setTitle("User Profile - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(parentWindow);
        setResizable(false);
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout());
        JLabel titleLabel = new JLabel("User Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(51, 51, 255));
        titlePanel.add(titleLabel);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Personal Information Section
        addSectionTitle(formPanel, gbc, 0, "Personal Information");
        addFormField(formPanel, gbc, 1, "First Name:", firstNameField);
        addFormField(formPanel, gbc, 2, "Last Name:", lastNameField);
        addFormField(formPanel, gbc, 3, "Username:", usernameField);
        addFormField(formPanel, gbc, 4, "Email:", emailField);
        addFormField(formPanel, gbc, 5, "Phone:", phoneField);
        
        // Address field (special handling for text area)
        gbc.gridx = 0; gbc.gridy = 6; gbc.anchor = GridBagConstraints.NORTHEAST;
        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        formPanel.add(addressLabel, gbc);
        
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        JScrollPane addressScrollPane = new JScrollPane(addressArea);
        addressScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        formPanel.add(addressScrollPane, gbc);
        
        // Preferences Section
        addSectionTitle(formPanel, gbc, 7, "Shopping Preferences");
        addFormField(formPanel, gbc, 8, "Preferred Size:", sizeCombo);
        addFormField(formPanel, gbc, 9, "Preferred Style:", styleCombo);
        addFormField(formPanel, gbc, 10, "Preferred Brands:", brandsField);
        
        // Make username and email non-editable
        usernameField.setEditable(false);
        usernameField.setBackground(new Color(240, 240, 240));
        emailField.setEditable(false);
        emailField.setBackground(new Color(240, 240, 240));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(changePasswordButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        
        // Message panel
        JPanel messagePanel = new JPanel(new FlowLayout());
        messagePanel.add(messageLabel);
        
        // Scroll pane for form
        JScrollPane formScrollPane = new JScrollPane(formPanel);
        formScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        formScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        // Add components to frame
        add(titlePanel, BorderLayout.NORTH);
        add(formScrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        bottomPanel.add(messagePanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void addSectionTitle(JPanel panel, GridBagConstraints gbc, int row, String title) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.WEST;
        JLabel sectionLabel = new JLabel(title);
        sectionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        sectionLabel.setForeground(new Color(51, 51, 255));
        sectionLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        panel.add(sectionLabel, gbc);
        gbc.gridwidth = 1; // Reset for subsequent fields
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        
        gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.EAST;
        panel.add(label, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        panel.add(field, gbc);
    }
    
    private void loadUserData() {
        // Load current user data into form fields
        firstNameField.setText(currentUser.getFirstName() != null ? currentUser.getFirstName() : "");
        lastNameField.setText(currentUser.getLastName() != null ? currentUser.getLastName() : "");
        usernameField.setText(currentUser.getUsername() != null ? currentUser.getUsername() : "");
        emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        phoneField.setText(currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "");
        addressArea.setText(currentUser.getAddress() != null ? currentUser.getAddress() : "");
        brandsField.setText(currentUser.getPreferredBrands() != null ? currentUser.getPreferredBrands() : "");
        
        // Set combo box selections
        if (currentUser.getPreferredSize() != null) {
            sizeCombo.setSelectedItem(currentUser.getPreferredSize());
        } else {
            sizeCombo.setSelectedIndex(0);
        }
        
        if (currentUser.getPreferredStyle() != null) {
            styleCombo.setSelectedItem(currentUser.getPreferredStyle());
        } else {
            styleCombo.setSelectedIndex(0);
        }
    }
    
    private void saveProfile() {
        // Validate input
        if (firstNameField.getText().trim().isEmpty()) {
            showMessage("First name is required");
            firstNameField.requestFocus();
            return;
        }
        
        if (lastNameField.getText().trim().isEmpty()) {
            showMessage("Last name is required");
            lastNameField.requestFocus();
            return;
        }
        
        // Update user object
        currentUser.setFirstName(firstNameField.getText().trim());
        currentUser.setLastName(lastNameField.getText().trim());
        currentUser.setPhoneNumber(phoneField.getText().trim());
        currentUser.setAddress(addressArea.getText().trim());
        
        // Update preferences
        String selectedSize = (String) sizeCombo.getSelectedItem();
        if (!"Not specified".equals(selectedSize)) {
            currentUser.setPreferredSize(selectedSize);
        } else {
            currentUser.setPreferredSize(null);
        }
        
        String selectedStyle = (String) styleCombo.getSelectedItem();
        if (!"Not specified".equals(selectedStyle)) {
            currentUser.setPreferredStyle(selectedStyle);
        } else {
            currentUser.setPreferredStyle(null);
        }
        
        currentUser.setPreferredBrands(brandsField.getText().trim());
        
        // Show success message
        showMessage("Profile updated successfully!", Color.GREEN);
        
        // Update parent window title if name changed
        parentWindow.setTitle("Varsity Fashion App - " + currentUser.getFullName());
    }
    
    private void changePassword() {
        ChangePasswordDialog dialog = new ChangePasswordDialog(this, currentUser);
        dialog.setVisible(true);
    }
    
    private void showMessage(String message) {
        showMessage(message, Color.RED);
    }
    
    private void showMessage(String message, Color color) {
        messageLabel.setText(message);
        messageLabel.setForeground(color);
        
        // Clear message after 3 seconds
        Timer timer = new Timer(3000, e -> messageLabel.setText(""));
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Dialog for changing password
     */
    private class ChangePasswordDialog extends JDialog {
        private JPasswordField currentPasswordField;
        private JPasswordField newPasswordField;
        private JPasswordField confirmPasswordField;
        private JButton changeButton;
        private JButton cancelButton;
        private JLabel messageLabel;
        
        public ChangePasswordDialog(JFrame parent, User user) {
            super(parent, "Change Password", true);
            initDialog();
        }
        
        private void initDialog() {
            setSize(400, 250);
            setLocationRelativeTo(getParent());
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            
            // Form fields
            currentPasswordField = new JPasswordField(20);
            newPasswordField = new JPasswordField(20);
            confirmPasswordField = new JPasswordField(20);
            
            changeButton = new JButton("Change Password");
            cancelButton = new JButton("Cancel");
            messageLabel = new JLabel("", SwingConstants.CENTER);
            messageLabel.setForeground(Color.RED);
            
            // Layout
            JPanel formPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            
            gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
            formPanel.add(new JLabel("Current Password:"), gbc);
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            formPanel.add(currentPasswordField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
            formPanel.add(new JLabel("New Password:"), gbc);
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            formPanel.add(newPasswordField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
            formPanel.add(new JLabel("Confirm Password:"), gbc);
            gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
            formPanel.add(confirmPasswordField, gbc);
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(cancelButton);
            buttonPanel.add(changeButton);
            
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
            add(messageLabel, BorderLayout.NORTH);
            
            // Action listeners
            changeButton.addActionListener(e -> performPasswordChange());
            cancelButton.addActionListener(e -> dispose());
            
            getRootPane().setDefaultButton(changeButton);
        }
        
        private void performPasswordChange() {
            String currentPassword = new String(currentPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            // Validation
            if (!currentUser.getPassword().equals(currentPassword)) {
                messageLabel.setText("Current password is incorrect");
                currentPasswordField.requestFocus();
                return;
            }
            
            if (newPassword.length() < 6) {
                messageLabel.setText("New password must be at least 6 characters");
                newPasswordField.requestFocus();
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                messageLabel.setText("New passwords do not match");
                confirmPasswordField.requestFocus();
                return;
            }
            
            // Update password
            currentUser.setPassword(newPassword);
            
            JOptionPane.showMessageDialog(this, "Password changed successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }
}
