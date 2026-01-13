package com.yourname.mongoapp.ui;

import com.mongodb.client.MongoDatabase;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    // --- New Custom Color Palette (Blue/Navy/Gray) ---
    private static final Color DEEP_NAVY = new Color(30, 52, 73);    // Primary Accent
    private static final Color PALE_GRAY = new Color(225, 227, 230);    // Main Background

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private MainMenu mainMenu;
    private AnalyticsPanel analyticsPanel;
    private VisualizationPanel visualizationPanel;
    private DataEntry dataEntryPanel;
    private ViewPanel viewPanel;
    private ConnectPanel connectPanel;

    // --- Swing Setup: Ensure L&F is set first ---
    static {
        setupLookAndFeel();
    }

    public MainFrame() {
        // Set Frame Properties
        setTitle("MongoDB GUI Application");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // 1. Set the background of the main panel to the theme's background color
        mainPanel.setBackground(PALE_GRAY);

        // 2. Initialize and Add Panels
        initializePanels();

        add(mainPanel);

        // Show ConnectPanel first
        cardLayout.show(mainPanel, "Connect");

        setVisible(true);
    }

    private void initializePanels() {
        // Initialize panels (passing 'this' for connection callback)
        connectPanel = new ConnectPanel(this);
        mainMenu = new MainMenu(cardLayout, mainPanel);
        analyticsPanel = new AnalyticsPanel(cardLayout, mainPanel);
        visualizationPanel = new VisualizationPanel(cardLayout, mainPanel);
        dataEntryPanel = new DataEntry(cardLayout, mainPanel);
        viewPanel = new ViewPanel(cardLayout, mainPanel);

        // Add panels to card layout
        mainPanel.add(connectPanel, "Connect");
        mainPanel.add(mainMenu, "MainMenu");
        mainPanel.add(analyticsPanel, "Analytics");
        mainPanel.add(visualizationPanel, "Visualization");
        mainPanel.add(dataEntryPanel, "DataEntry");
        mainPanel.add(viewPanel, "ViewPanel");
    }


    // --- Database Management Logic ---

    // Provide getter methods to set database on all panels
    public void setDatabase(MongoDatabase db) {
        analyticsPanel.setDatabase(db);
        visualizationPanel.setDatabase(db);
        dataEntryPanel.setDatabase(db);
        viewPanel.setDatabase(db);
    }

    public void onConnected(MongoDatabase db) {
        // set database for all panels
        setDatabase(db);

        // Switch to main menu
        cardLayout.show(mainPanel, "MainMenu");
    }

    // --- L&F Setup (Centralized in MainFrame) ---
    private static void setupLookAndFeel() {
        try {
            // Apply Nimbus for a modern look with soft corners
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Could not set Nimbus L&F. Defaulting to system style.");
        }
    }
}