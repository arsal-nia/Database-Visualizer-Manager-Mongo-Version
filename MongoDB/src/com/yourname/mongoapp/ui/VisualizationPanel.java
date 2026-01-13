package com.yourname.mongoapp.ui;

import com.mongodb.client.MongoDatabase;

import javax.swing.*;
import java.awt.*;

public class VisualizationPanel extends JPanel {

    // --- DARK BLUE/GRAY THEME COLORS ---
    private static final Color PRIMARY_BG = new Color(28, 48, 74);   // #1C304A (Main Background)
    private static final Color SECONDARY_BG = new Color(43, 74, 111); // #2B4A6F (Panel, Button BG)
    private static final Color FONT_LIGHT = new Color(217, 217, 217); // #D9D9D9 (Text/Foreground)
    private static final Color GRID_COLOR = new Color(60, 90, 120); // Border/Grid color
    private static final Color BTN_HOVER = new Color(60, 100, 145); // Button hover

    private CardLayout cardLayout;
    private JPanel mainContainer;
    private MongoDatabase database;

    private JComboBox<String> collectionBox;
    private JComboBox<String> xFieldBox;
    private JComboBox<String> yFieldBox;
    private JComboBox<String> chartTypeBox;
    private JPanel chartContainer;

    public VisualizationPanel(CardLayout cl, JPanel container) {
        this.cardLayout = cl;
        this.mainContainer = container;

        setLayout(new BorderLayout());
        // Use PRIMARY_BG
        setBackground(PRIMARY_BG);

        // Top panel
        JPanel top = new JPanel(new FlowLayout());
        // Use SECONDARY_BG
        top.setBackground(SECONDARY_BG);

        collectionBox = new JComboBox<>();
        xFieldBox = new JComboBox<>();
        yFieldBox = new JComboBox<>();
        chartTypeBox = new JComboBox<>(new String[]{"Area", "Bar", "Histogram", "Line", "Pie", "Scatter"});

        // Style all JComboBoxes
        styleComboBox(collectionBox);
        styleComboBox(xFieldBox);
        styleComboBox(yFieldBox);
        styleComboBox(chartTypeBox);

        JButton btnGenerate = styledButton("Generate");
        JButton btnBack = styledButton("Back");

        top.add(createLabel("Collection:"));
        top.add(collectionBox);
        top.add(createLabel("X Field:"));
        top.add(xFieldBox);
        top.add(createLabel("Y Field:"));
        top.add(yFieldBox);
        top.add(createLabel("Chart Type:"));
        top.add(chartTypeBox);
        top.add(btnGenerate);
        top.add(btnBack);

        add(top, BorderLayout.NORTH);

        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(PRIMARY_BG); // Set chart container background
        add(chartContainer, BorderLayout.CENTER);

        btnBack.addActionListener(e -> cardLayout.show(mainContainer, "MainMenu"));
        btnGenerate.addActionListener(e -> generateChart());

        collectionBox.addActionListener(e -> populateFields());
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


    public void setDatabase(MongoDatabase db) {
        this.database = db;
        collectionBox.removeAllItems();
        if (db != null) {
            for (String name : db.listCollectionNames()) collectionBox.addItem(name);
        }
    }

    private void populateFields() {
        if (database != null && collectionBox.getSelectedItem() != null) {
            String colName = (String) collectionBox.getSelectedItem();
            xFieldBox.removeAllItems();
            yFieldBox.removeAllItems();
            try {
                for (String key : database.getCollection(colName).find().first().keySet()) {
                    xFieldBox.addItem(key);
                    yFieldBox.addItem(key);
                }
            } catch (Exception ignored) {}
        }
    }

    private void generateChart() {
        if (database == null || collectionBox.getSelectedItem() == null) return;

        String col = (String) collectionBox.getSelectedItem();
        String xField = (String) xFieldBox.getSelectedItem();
        String yField = (String) yFieldBox.getSelectedItem();
        String chartType = (String) chartTypeBox.getSelectedItem();

        Visualization vis = new Visualization(database);
        chartContainer.removeAll();

        try {
            switch (chartType) {
                case "Area":
                    chartContainer.add(vis.areaChart(col, xField, yField), BorderLayout.CENTER);
                    break;
                case "Bar":
                    chartContainer.add(vis.barChart(col, xField, yField), BorderLayout.CENTER);
                    break;
                case "Histogram":
                    chartContainer.add(vis.histogramChart(col, xField), BorderLayout.CENTER);
                    break;
                case "Line":
                    chartContainer.add(vis.lineChart(col, xField, yField), BorderLayout.CENTER);
                    break;
                case "Pie":
                    chartContainer.add(vis.pieChart(col, xField), BorderLayout.CENTER);
                    break;
                case "Scatter":
                    chartContainer.add(vis.scatterChart(col, xField, yField), BorderLayout.CENTER);
                    break;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating chart: " + ex.getMessage());
        }

        chartContainer.revalidate();
        chartContainer.repaint();
    }
}