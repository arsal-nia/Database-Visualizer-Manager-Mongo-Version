package com.yourname.mongoapp.ui;

import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;

public class AnalyticsPanel extends JPanel {

    // --- DARK BLUE/GRAY THEME COLORS ---
    private static final Color PRIMARY_BG = new Color(28, 48, 74);   // #1C304A (Main Background)
    private static final Color SECONDARY_BG = new Color(43, 74, 111); // #2B4A6F (Panel, Button BG)
    private static final Color FONT_LIGHT = new Color(217, 217, 217); // #D9D9D9 (Text/Foreground)
    private static final Color FIELD_BG = new Color(20, 35, 55); // Darker BG for input fields/output
    private static final Color GRID_COLOR = new Color(60, 90, 120); // Border/Grid color
    private static final Color BTN_HOVER = new Color(60, 100, 145); // Button hover

    private MongoDatabase database;
    private Analytics analytics;

    private JComboBox<String> collectionBox;
    private JComboBox<String> fieldBox;
    private JComboBox<String> operationCombo;
    private JTextField whereField;
    private JTextArea outputArea;
    private JButton runButton, backButton;

    private CardLayout cardLayout;
    private JPanel mainContainer;

    public AnalyticsPanel(CardLayout cl, JPanel container) {
        this.cardLayout = cl;
        this.mainContainer = container;

        setLayout(new BorderLayout());
        // Use PRIMARY_BG
        setBackground(PRIMARY_BG);

        // ***** HEADER *****
        JLabel title = new JLabel("Analytics", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(FONT_LIGHT);
        add(title, BorderLayout.NORTH);

        // ***** TOP PANEL *****
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        // Use SECONDARY_BG
        topPanel.setBackground(SECONDARY_BG);

        // Initialize components
        collectionBox = new JComboBox<>();
        fieldBox = new JComboBox<>();
        operationCombo = new JComboBox<>(new String[]{"COUNT", "SUM", "AVG", "MIN", "MAX"});
        whereField = new JTextField(15);

        // Style components
        styleComboBox(collectionBox);
        styleComboBox(fieldBox);
        styleComboBox(operationCombo);
        styleField(whereField);

        runButton = styledButton("Run");
        backButton = styledButton("Back");

        topPanel.add(createLabel("Collection:"));
        topPanel.add(collectionBox);
        topPanel.add(createLabel("Field:"));
        topPanel.add(fieldBox);
        topPanel.add(createLabel("Operation:"));
        topPanel.add(operationCombo);
        topPanel.add(createLabel("WHERE (optional):"));
        topPanel.add(whereField);
        topPanel.add(runButton);
        topPanel.add(backButton);

        add(topPanel, BorderLayout.PAGE_START);

        // ***** OUTPUT AREA *****
        outputArea = new JTextArea();
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 15));
        // Use a noticeable color for output
        outputArea.setForeground(new Color(135, 206, 250)); // Sky Blue for output
        outputArea.setBackground(FIELD_BG);
        outputArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(GRID_COLOR));
        add(scrollPane, BorderLayout.CENTER);

        // ***** ACTIONS *****
        runButton.addActionListener(e -> runAnalytics());
        backButton.addActionListener(e -> cardLayout.show(mainContainer, "MainMenu"));
        collectionBox.addActionListener(e -> updateFields());
    }

    // --- STYLING HELPERS ---

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(FONT_LIGHT);
        return label;
    }

    private JButton styledButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(SECONDARY_BG);
        b.setForeground(FONT_LIGHT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);

        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRID_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(BTN_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(SECONDARY_BG);
            }
        });
        return b;
    }

    private void styleComboBox(JComboBox<String> c) {
        c.setBackground(SECONDARY_BG);
        c.setForeground(FONT_LIGHT);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRID_COLOR, 1),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        c.setOpaque(true);
    }

    private void styleField(JTextField f) {
        f.setBackground(FIELD_BG);
        f.setForeground(FONT_LIGHT);
        f.setCaretColor(FONT_LIGHT);
        f.setBorder(BorderFactory.createLineBorder(GRID_COLOR));
    }


    public void setDatabase(MongoDatabase db) {
        this.database = db;
        this.analytics = new Analytics(db);

        collectionBox.removeAllItems();
        fieldBox.removeAllItems();

        if (db != null) {
            for (String name : db.listCollectionNames()) {
                collectionBox.addItem(name);
            }
        }
    }

    private void updateFields() {
        fieldBox.removeAllItems();
        if (database == null || collectionBox.getSelectedItem() == null) return;

        String collection = (String) collectionBox.getSelectedItem();
        String[] fields = analytics.getFields(collection);
        for (String f : fields) fieldBox.addItem(f);
    }

    private void runAnalytics() {
        if (database == null || collectionBox.getSelectedItem() == null) return;

        String collection = (String) collectionBox.getSelectedItem();
        String field = fieldBox.getSelectedItem() != null ? (String) fieldBox.getSelectedItem() : null;
        String operation = (String) operationCombo.getSelectedItem();
        String whereText = whereField.getText().trim();

        Document filter = new Document();
        if (!whereText.isEmpty()) {
            try {
                filter = Document.parse(whereText);
            } catch (Exception e) {
                outputArea.setText("Invalid WHERE JSON: " + e.getMessage());
                return;
            }
        }

        try {
            if (operation.equalsIgnoreCase("COUNT")) {
                long count = analytics.countDocs(collection, filter);
                outputArea.setText("Total documents in `" + collection + "`: " + count);
            } else {
                if (field == null) {
                    outputArea.setText("Please select a field for this operation.");
                    return;
                }
                String mongoOp = "$" + operation.toLowerCase();
                Document result = analytics.aggregateOne(collection, field, mongoOp, filter);
                if (result == null || result.get("value") == null) {
                    outputArea.setText("No results.");
                } else {
                    outputArea.setText(operation + " of `" + field + "`: " + result.get("value"));
                }
            }
        } catch (Exception e) {
            outputArea.setText("Error running analytics: " + e.getMessage());
        }
    }
}