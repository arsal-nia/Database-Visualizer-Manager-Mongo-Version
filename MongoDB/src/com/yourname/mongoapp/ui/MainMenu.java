package com.yourname.mongoapp.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;

public class MainMenu extends JPanel {

    // --- Color Palette from MainFrame ---
    private static final Color DEEP_NAVY = new Color(30, 52, 73);    // Primary Accent/Sidebar
    private static final Color MID_BLUE = new Color(51, 84, 114);     // Button Hover
    private static final Color PALE_GRAY = new Color(225, 227, 230);    // Main Background
    private static final Color SLATE_GRAY = new Color(102, 127, 145);  // Text

    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Define a constant for the uniform button width
    private static final int BUTTON_WIDTH = 240;
    private static final int BUTTON_HEIGHT = 54; // Calculated from border (15+15+~24 icon height)

    public MainMenu(CardLayout cardLayout, JPanel mainPanel) {
        this.cardLayout = cardLayout;
        this.mainPanel = mainPanel;

        // 1. Main Panel Setup: Use BorderLayout for the Sidebar and Content split
        setLayout(new BorderLayout(0, 0));
        setBackground(PALE_GRAY);

        // 2. Create the Layered Sidebar Navigation (Layer 1)
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // 3. Create the Main Content Area (Layer 2)
        JPanel contentArea = createContentArea();
        add(contentArea, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        // Use BorderLayout for the sidebar to position the Header, Grid Buttons, and Disconnect Button
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(DEEP_NAVY);
        panel.setPreferredSize(new Dimension(280, 800));
        panel.setBorder(new EmptyBorder(30, 20, 30, 20)); // Total width of center area: 280 - 20 - 20 = 240

        // --- 1. Sidebar Header ---
        JLabel appTitle = new JLabel("<html><b style='font-size:18px;'>DB MANAGER</b></html>", SwingConstants.CENTER);
        appTitle.setForeground(Color.WHITE);
        panel.add(appTitle, BorderLayout.NORTH);

        // --- 2. Navigation List (Center) ---
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS)); // Stack components vertically
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(40, 0, 40, 0));

        // Add buttons in a stack
        navList.add(createNavButton("Analytics", "Analytics", "/icons/analytics.png"));
        navList.add(Box.createVerticalStrut(15)); // Add vertical space between buttons
        navList.add(createNavButton("Visualization", "Visualization", "/icons/chart.png"));
        navList.add(Box.createVerticalStrut(15));
        navList.add(createNavButton("Data Entry", "DataEntry", "/icons/data_entry.png"));
        navList.add(Box.createVerticalStrut(15));
        navList.add(createNavButton("View Data", "ViewPanel", "/icons/view_data.png"));

        panel.add(navList, BorderLayout.CENTER);

        // --- 3. Disconnect Button (South) ---
        // Note: The Disconnect button already had the correct setMaximumSize line.
        JButton disconnectButton = createNavButton("Disconnect", "Connect", "/icons/disconnect.png");
        disconnectButton.setMaximumSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT)); // Use the same maximum size
        panel.add(disconnectButton, BorderLayout.SOUTH);

        return panel;
    }

    // --- Button Factory Method ---
    private JButton createNavButton(String text, String panelName, String iconPath) {
        JButton button = new JButton(text);

        // 💡 CRUCIAL FIX: Set Maximum Size to ensure uniform width
        // This forces the BoxLayout manager to respect the fixed width.
        button.setMaximumSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));

        // *** IMAGE LOADING ***
        try {
            // Load the image from the classpath (assuming /icons folder is in the resources/classpath)
            URL iconURL = getClass().getResource(iconPath);
            if (iconURL != null) {
                // Resize icon to 24x24 pixels
                ImageIcon originalIcon = new ImageIcon(iconURL);
                Image image = originalIcon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                button.setIcon(new ImageIcon(image));
                // Align icon and text
                button.setHorizontalAlignment(SwingConstants.LEFT); // Left align content
                button.setIconTextGap(15); // Space between icon and text
            } else {
                System.err.println("Icon not found: " + iconPath);
            }
        } catch (Exception ex) {
            System.err.println("Error loading icon: " + ex.getMessage());
        }

        // Set button alignment so it uses the full width of the BoxLayout container
        // Combined with setMaximumSize, this ensures the button stretches.
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- Button Styling ---
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(MID_BLUE);
        button.setFocusPainted(false);
        // Padding for height consistency
        button.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        // --- Action and Hover Effects ---
        button.addActionListener(e -> cardLayout.show(mainPanel, panelName));

        button.addChangeListener(e -> {
            ButtonModel model = button.getModel();
            Color baseColor = MID_BLUE;
            if (panelName.equals("Connect")) {
                // Use a slightly different color for the important disconnect button
                baseColor = DEEP_NAVY.brighter();
            }

            if (model.isRollover() || model.isPressed()) {
                button.setBackground(baseColor.brighter());
            } else {
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    private JPanel createContentArea() {
        // Content area for the welcome message
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PALE_GRAY);
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));

        // --- Welcome Message ---
        JLabel welcomeLabel = new JLabel("Welcome to the MongoDB Manager", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        welcomeLabel.setForeground(DEEP_NAVY);

        JLabel instructLabel = new JLabel("<html><div style='text-align: center;'>Use the sidebar to navigate<br> and manage your data.</div></html>", SwingConstants.CENTER);
        instructLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        instructLabel.setForeground(SLATE_GRAY);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        panel.add(welcomeLabel, gbc);

        gbc.gridy = 1;
        panel.add(Box.createVerticalStrut(20), gbc);

        gbc.gridy = 2;
        panel.add(instructLabel, gbc);

        return panel;
    }
}