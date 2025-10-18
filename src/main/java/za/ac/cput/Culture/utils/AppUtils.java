package za.ac.cput.culture.main.Utils;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Utility class with common helper methods for the Varsity Fashion App
 */
public class AppUtils {

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // Phone number validation pattern (South African format)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(\\+27|0)[6-8][0-9]{8}$"
    );

    // Currency formatter for South African Rand
    private static final NumberFormat CURRENCY_FORMATTER
            = NumberFormat.getCurrencyInstance(new Locale("en", "ZA"));

    /**
     * Validates an email address
     *
     * @param email The email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates a phone number (South African format)
     *
     * @param phone The phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Formats a price as South African Rand currency
     *
     * @param amount The amount to format
     * @return Formatted currency string
     */
    public static String formatCurrency(double amount) {
        return CURRENCY_FORMATTER.format(amount).replace("ZAR", "R");
    }

    /**
     * Validates that a string is not null or empty
     *
     * @param str The string to validate
     * @return true if valid (not null and not empty after trim), false
     * otherwise
     */
    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Validates password strength
     *
     * @param password The password to validate
     * @return ValidationResult with validation status and message
     */
    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return new ValidationResult(false, "Password cannot be empty");
        }

        if (password.length() < 6) {
            return new ValidationResult(false, "Password must be at least 6 characters long");
        }

        if (password.length() > 50) {
            return new ValidationResult(false, "Password must be less than 50 characters");
        }

        // Check for at least one letter and one number for stronger passwords
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasNumber = password.matches(".*[0-9].*");

        if (!hasLetter || !hasNumber) {
            return new ValidationResult(true, "Password is valid but could be stronger with both letters and numbers");
        }

        return new ValidationResult(true, "Strong password");
    }

    /**
     * Creates a styled button with consistent appearance
     *
     * @param text Button text
     * @param backgroundColor Background color
     * @param textColor Text color
     * @return Styled JButton
     */
    public static JButton createStyledButton(String text, Color backgroundColor, Color textColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(textColor);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(true);
        return button;
    }

    /**
     * Centers a window on screen
     *
     * @param window The window to center
     */
    public static void centerWindow(Window window) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension windowSize = window.getSize();

        int x = (screenSize.width - windowSize.width) / 2;
        int y = (screenSize.height - windowSize.height) / 2;

        window.setLocation(x, y);
    }

    /**
     * Shows a confirmation dialog with custom message
     *
     * @param parent Parent component
     * @param message Message to display
     * @param title Dialog title
     * @return true if user confirmed, false otherwise
     */
    public static boolean showConfirmDialog(Component parent, String message, String title) {
        int result = JOptionPane.showConfirmDialog(
                parent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Shows an error message dialog
     *
     * @param parent Parent component
     * @param message Error message
     * @param title Dialog title
     */
    public static void showErrorDialog(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Shows an information message dialog
     *
     * @param parent Parent component
     * @param message Information message
     * @param title Dialog title
     */
    public static void showInfoDialog(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Shows a warning message dialog
     *
     * @param parent Parent component
     * @param message Warning message
     * @param title Dialog title
     */
    public static void showWarningDialog(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                title,
                JOptionPane.WARNING_MESSAGE
        );
    }

    /**
     * Capitalizes the first letter of a string
     *
     * @param str The string to capitalize
     * @return Capitalized string
     */
    public static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    /**
     * Generates a random order number
     *
     * @return Random order number string
     */
    public static String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis();
    }

    /**
     * Formats a user's full name
     *
     * @param firstName First name
     * @param lastName Last name
     * @return Formatted full name
     */
    public static String formatFullName(String firstName, String lastName) {
        StringBuilder fullName = new StringBuilder();

        if (isNotEmpty(firstName)) {
            fullName.append(capitalize(firstName.trim()));
        }

        if (isNotEmpty(lastName)) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(capitalize(lastName.trim()));
        }

        return fullName.toString();
    }

    /**
     * Creates a loading dialog
     *
     * @param parent Parent component
     * @param message Loading message
     * @return JDialog for loading
     */
    public static JDialog createLoadingDialog(Component parent, String message) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Loading");
        dialog.setModal(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setSize(250, 100);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);

        panel.add(label, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setLocationRelativeTo(parent);

        return dialog;
    }

    /**
     * Validation result class
     */
    public static class ValidationResult {

        private final boolean isValid;
        private final String message;

        public ValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }

        public boolean isValid() {
            return isValid;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Application color constants
     */
    public static class Colors {

        public static final Color PRIMARY_BLUE = new Color(51, 51, 255);
        public static final Color SUCCESS_GREEN = new Color(102, 204, 102);
        public static final Color WARNING_ORANGE = new Color(255, 153, 51);
        public static final Color ERROR_RED = new Color(255, 102, 102);
        public static final Color NEUTRAL_GRAY = new Color(153, 153, 153);
        public static final Color LIGHT_GRAY = new Color(240, 240, 240);
        public static final Color DARK_GRAY = new Color(102, 102, 102);
        public static final Color PURPLE = new Color(153, 102, 255);
        public static final Color CART_RED = new Color(204, 51, 51);
    }
}
