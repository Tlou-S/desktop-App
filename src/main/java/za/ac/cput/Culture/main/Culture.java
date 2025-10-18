package za.ac.cput.culture.main;

import javax.swing.*;
import java.awt.*;
import za.ac.cput.culture.main.viewGui.LoginWindow;

/**
 * Main application class for the App Entry point for the desktop
 * application
 */
public class Culture {

    public static void main(String[] args) {
        // Set system look and feel for better native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
            // Continue with default look and feel
        }

        // Set application properties
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Show splash screen (optional)
        showSplashScreen();

        // Launch the main application on the Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Initialize and show the login window
                    LoginWindow loginWindow = new LoginWindow();
                    loginWindow.setVisible(true);

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Error starting application: " + e.getMessage(),
                            "Application Error",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        });
    }

    /**
     * Shows a simple splash screen while the application loads
     */
    private static void showSplashScreen() {
        JWindow splash = new JWindow();
        splash.setSize(400, 300);
        splash.setLocationRelativeTo(null);

        // Create splash content
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createLineBorder(new Color(51, 51, 255), 2));

        // Logo/Title area
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("4DE CULTURE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(51, 51, 255));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Student Fashion Made Easy", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 16));
        subtitleLabel.setForeground(new Color(102, 102, 102));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel versionLabel = new JLabel("Version 1.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        versionLabel.setForeground(new Color(153, 153, 153));
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(Box.createVerticalGlue());
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(10));
        titlePanel.add(subtitleLabel);
        titlePanel.add(Box.createVerticalStrut(20));
        titlePanel.add(versionLabel);
        titlePanel.add(Box.createVerticalGlue());

        // Loading area
        JPanel loadingPanel = new JPanel(new FlowLayout());
        loadingPanel.setBackground(Color.WHITE);

        JLabel loadingLabel = new JLabel("Loading...");
        loadingLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        loadingLabel.setForeground(new Color(102, 102, 102));

        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(200, 20));

        loadingPanel.add(loadingLabel);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout());
        footerPanel.setBackground(Color.WHITE);

        JLabel footerLabel = new JLabel("© 2025 KS Group 4 - PRT262S");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        footerLabel.setForeground(new Color(153, 153, 153));
        footerPanel.add(footerLabel);

        // Assemble splash screen
        content.add(titlePanel, BorderLayout.CENTER);
        content.add(loadingPanel, BorderLayout.SOUTH);
        content.add(footerPanel, BorderLayout.PAGE_END);

        splash.add(content);
        splash.setVisible(true);

        // Simulate loading time
        Timer timer = new Timer(3000, e -> splash.dispose());
        timer.setRepeats(false);
        timer.start();

        // Keep splash visible for a short time
        try {
            Thread.sleep(3500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        splash.dispose();
    }

    /**
     * Application information and constants
     */
    public static class AppInfo {

        public static final String APP_NAME = "4DE CULTURE";
        public static final String VERSION = "1.0.0";
        public static final String DEVELOPERS = "KS Group 4 - PRT262S";
        public static final String UNIVERSITY = "Your University Name";

        public static String getAboutInfo() {
            return String.format(
                    "%s v%s\n\n"
                    + "A desktop application designed for varsity students\n"
                    + "to find stylish, comfortable, and affordable clothing.\n\n"
                    + "Developed by: %s\n"
                    + "Institution: %s\n\n"
                    + "Features:\n"
                    + "• Browse clothing by style categories\n"
                    + "• Search and filter products\n"
                    + "• Shopping cart functionality\n"
                    + "• User profiles and preferences\n"
                    + "• Simple checkout process",
                    APP_NAME, VERSION, DEVELOPERS, UNIVERSITY
            );
        }
    }

    /**
     * Utility method to show application information
     */
    public static void showAboutDialog(Component parent) {
        JOptionPane.showMessageDialog(parent,
                AppInfo.getAboutInfo(),
                "About " + AppInfo.APP_NAME,
                JOptionPane.INFORMATION_MESSAGE);
    }
}
