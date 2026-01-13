package com.yourname.mongoapp.ui;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;



import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer; // Added for robust table header styling
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Vector;

public class DataEntry extends JPanel {

    private MongoDatabase database;
    private CardLayout cardLayout;
    private JPanel mainContainer;

    private JComboBox<String> collectionBox;
    private JTable table;
    private DefaultTableModel tableModel;
    private JPanel formPanel;
    private LinkedHashMap<String, JTextField> fieldMap = new LinkedHashMap<>();
    private JLabel statusLabel;

    // --- DARK BLUE/GRAY THEME COLORS (Based on user's palette) ---
    private final Color PRIMARY_BG = new Color(28, 48, 74);   // #1C304A (Main Background, replaced BG_DARK)
    private final Color SECONDARY_BG = new Color(43, 74, 111); // #2B4A6F (Panel, Button BG, replaced BG_PANEL, BTN_DARK)
    private final Color FONT_LIGHT = new Color(217, 217, 217); // #D9D9D9 (Text/Foreground, replaced FONT_WHITE)
    private final Color FIELD_TABLE_BG = new Color(20, 35, 55); // #203555 (Field/Table Cell Background, replaced BG_FIELD, TABLE_BG)
    private final Color GRID_COLOR_NEW = new Color(60, 90, 120); // #605A78 (Border/Grid Color, replaced GRID_COLOR)
    private final Color BTN_HOVER_NEW = new Color(60, 100, 145); // Lighter shade for hover, replaced BTN_HOVER
    private final Color SELECTION_BG = new Color(55, 85, 125); // Selection row background

    public DataEntry(CardLayout cl, JPanel container) {
        this.cardLayout = cl;
        this.mainContainer = container;
        setLayout(new BorderLayout(10, 10));
        // Use PRIMARY_BG
        setBackground(PRIMARY_BG);

        // ---------------- TOP PANEL (ONLY ComboBox) ----------------
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        // Use SECONDARY_BG
        top.setBackground(SECONDARY_BG);

        collectionBox = new JComboBox<>();
        styleComboBox(collectionBox);

        JLabel lbl = new JLabel("Collection:");
        lbl.setForeground(FONT_LIGHT);

        top.add(lbl);
        top.add(collectionBox);

        add(top, BorderLayout.NORTH);

        // ---------------- SPLIT PANE ----------------
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerSize(3);
        splitPane.setResizeWeight(0.6);
        // Use PRIMARY_BG
        splitPane.setBackground(PRIMARY_BG);

        // LEFT: TABLE
        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane tableScroll = new JScrollPane(table);
        styleScrollPane(tableScroll);
        splitPane.setLeftComponent(tableScroll);

        // RIGHT: FORM
        formPanel = new JPanel(new GridBagLayout());
        // Use SECONDARY_BG
        formPanel.setBackground(SECONDARY_BG);

        JScrollPane formScroll = new JScrollPane(formPanel);
        styleScrollPane(formScroll);
        splitPane.setRightComponent(formScroll);

        add(splitPane, BorderLayout.CENTER);

        // ---------------- BOTTOM BAR (CRUD BUTTONS) ----------------
        JPanel bottom = new JPanel(new BorderLayout());
        // Use SECONDARY_BG
        bottom.setBackground(SECONDARY_BG);

        // LEFT SIDE BUTTON BAR
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(SECONDARY_BG);

        JButton btnLoad = styledButton("Load");
        JButton btnInsert = styledButton("Insert");
        JButton btnUpdate = styledButton("Update");
        JButton btnDelete = styledButton("Delete");
        JButton btnBack = styledButton("Back");

        btnPanel.add(btnLoad);
        btnPanel.add(btnInsert);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnBack);

        // RIGHT SIDE: STATUS LABEL
        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(FONT_LIGHT);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setBackground(SECONDARY_BG);
        statusPanel.add(statusLabel);

        bottom.add(btnPanel, BorderLayout.WEST);
        bottom.add(statusPanel, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);

        // ---------------- BUTTON ACTIONS ----------------
        btnBack.addActionListener(e -> cardLayout.show(mainContainer, "MainMenu"));
        btnLoad.addActionListener(e -> loadCollection());
        btnInsert.addActionListener(e -> insertDocument());
        btnUpdate.addActionListener(e -> updateDocument());
        btnDelete.addActionListener(e -> deleteDocument());

        // Autofill form on table click
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                for (int i = 0; i < table.getColumnCount(); i++) {
                    String key = table.getColumnName(i);
                    Object val = table.getValueAt(row, i);
                    if (fieldMap.containsKey(key)) {
                        fieldMap.get(key).setText(val != null ? val.toString() : "");
                    }
                }
            }
        });
    }

    public void setDatabase(MongoDatabase db) {
        this.database = db;
        collectionBox.removeAllItems();
        if (db != null)
            for (String name : db.listCollectionNames()) collectionBox.addItem(name);
    }

    // ---------------- STYLE HELPERS (UPDATED) ----------------

    private JButton styledButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(SECONDARY_BG);
        b.setForeground(FONT_LIGHT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);

        // Use Compound Border for clean appearance
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRID_COLOR_NEW, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        b.setPreferredSize(new Dimension(100, 35));

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { b.setBackground(BTN_HOVER_NEW); }
            public void mouseExited(java.awt.event.MouseEvent evt) { b.setBackground(SECONDARY_BG); }
        });
        return b;
    }

    private void styleTable(JTable t) {
        t.setBackground(FIELD_TABLE_BG);
        t.setForeground(FONT_LIGHT);
        t.setGridColor(GRID_COLOR_NEW);
        t.setSelectionBackground(SELECTION_BG);
        t.setSelectionForeground(FONT_LIGHT);

        // Table Header Styling
        t.getTableHeader().setBackground(SECONDARY_BG);
        t.getTableHeader().setForeground(FONT_LIGHT);
        t.getTableHeader().setOpaque(true);

        // Robust header styling via renderer
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(SECONDARY_BG);
        headerRenderer.setForeground(FONT_LIGHT);
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        t.getTableHeader().setDefaultRenderer(headerRenderer);
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.getViewport().setBackground(PRIMARY_BG);
        sp.setBorder(BorderFactory.createLineBorder(GRID_COLOR_NEW));
    }

    private void styleComboBox(JComboBox<String> c) {
        c.setBackground(SECONDARY_BG);
        c.setForeground(FONT_LIGHT);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRID_COLOR_NEW, 1),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        c.setOpaque(true);
    }

    private void styleField(JTextField f) {
        f.setBackground(FIELD_TABLE_BG);
        f.setForeground(FONT_LIGHT);
        f.setCaretColor(FONT_LIGHT);
        f.setBorder(BorderFactory.createLineBorder(GRID_COLOR_NEW));
    }

    private void styleLabel(JLabel l) {
        l.setForeground(FONT_LIGHT);
    }

    // ---------------- CRUD LOGIC ----------------

    private void loadCollection() {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        fieldMap.clear();
        formPanel.removeAll();
        statusLabel.setText("Loading...");

        if (database == null || collectionBox.getSelectedItem() == null) return;

        String colName = (String) collectionBox.getSelectedItem();
        MongoCollection<Document> col = database.getCollection(colName);

        Document first = col.find().first();
        if (first == null) {
            statusLabel.setText("No documents in collection.");
            formPanel.revalidate();
            formPanel.repaint();
            return;
        }

        int y = 0;

        // Columns + Form fields
        for (String key : first.keySet()) {
            tableModel.addColumn(key);

            JLabel label = new JLabel(key + ":");
            styleLabel(label);
            JTextField field = new JTextField(15);
            styleField(field);
            fieldMap.put(key, field);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5,5,5,5);
            gbc.gridx = 0; gbc.gridy = y; gbc.anchor = GridBagConstraints.WEST;
            formPanel.add(label, gbc);

            gbc.gridx = 1;
            formPanel.add(field, gbc);

            y++;
        }

        // Load table rows
        for (Document doc : col.find()) {
            Vector<Object> rowData = new Vector<>();
            for (String key : first.keySet())
                rowData.add(doc.get(key));
            tableModel.addRow(rowData);
        }

        formPanel.revalidate();
        formPanel.repaint();
        statusLabel.setText("Collection loaded: " + colName);
    }
    private void insertDocument() {
        if (database == null || collectionBox.getSelectedItem() == null) return;

        String colName = (String) collectionBox.getSelectedItem();
        MongoCollection<Document> col = database.getCollection(colName);

        Document doc = new Document();

        // --- Handle _id (must be string) ---
        String idText = fieldMap.containsKey("_id") ? fieldMap.get("_id").getText().trim() : "";
        if (idText.isEmpty()) {
            statusLabel.setText("Error: _id is required and must be a string.");
            return;
        }
        doc.append("_id", idText);

        // --- Other fields ---
        for (String key : fieldMap.keySet()) {
            if (key.equals("_id")) continue;
            String val = fieldMap.get(key).getText().trim();

            if (val.isEmpty()) {
                doc.append(key, null);
            }
            else if (key.endsWith("_id")) {
                // Foreign key: dynamically check any collection for matching _id (as string)
                boolean fkFound = false;
                for (String otherColName : database.listCollectionNames()) {
                    MongoCollection<Document> refCol = database.getCollection(otherColName);
                    if (refCol.find(new Document("_id", val)).first() != null) {
                        fkFound = true;
                        break;
                    }
                }

                if (!fkFound) {
                    statusLabel.setText("Foreign key '" + val + "' does not exist in any collection.");
                    return;
                }

                doc.append(key, val);
            }
            else {
                // Try integer
                try {
                    int intVal = Integer.parseInt(val);
                    doc.append(key, intVal);
                } catch (NumberFormatException e1) {
                    // Try double
                    try {
                        double dblVal = Double.parseDouble(val);
                        doc.append(key, dblVal);
                    } catch (NumberFormatException e2) {
                        // Otherwise store as string
                        doc.append(key, val);
                    }
                }
            }
        }

        try {
            col.insertOne(doc);
            loadCollection();
            statusLabel.setText("Document inserted with _id = " + idText);
        } catch (Exception e) {
            statusLabel.setText("Insert failed: " + e.getMessage());
        }
    }



    private void updateDocument() {
        if (database == null || collectionBox.getSelectedItem() == null) return;

        int row = table.getSelectedRow();
        if (row == -1) {
            statusLabel.setText("Select a row to update.");
            return;
        }

        String colName = (String) collectionBox.getSelectedItem();
        MongoCollection<Document> col = database.getCollection(colName);

        Object idVal = table.getValueAt(row, 0);
        if (!(idVal instanceof String)) {
            statusLabel.setText("Cannot update: _id is not a string.");
            return;
        }

        Document filter = new Document("_id", idVal);
        Document newDoc = new Document("_id", idVal);

        for (String key : fieldMap.keySet()) {
            if (key.equals("_id")) continue;
            String val = fieldMap.get(key).getText().trim();

            if (val.isEmpty()) {
                newDoc.append(key, null);
            }
            // Foreign key: dynamically check any collection for matching _id
            else if (key.endsWith("_id")) {
                boolean fkFound = false;
                for (String otherColName : database.listCollectionNames()) {
                    MongoCollection<Document> refCol = database.getCollection(otherColName);
                    if (refCol.find(new Document("_id", val)).first() != null) {
                        fkFound = true;
                        break;
                    }
                }

                if (!fkFound) {
                    statusLabel.setText("Foreign key '" + val + "' does not exist in any collection.");
                    return;
                }

                newDoc.append(key, val);
            }
            else {
                // Try integer
                try {
                    int intVal = Integer.parseInt(val);
                    newDoc.append(key, intVal);
                } catch (NumberFormatException e1) {
                    // Try double
                    try {
                        double dblVal = Double.parseDouble(val);
                        newDoc.append(key, dblVal);
                    } catch (NumberFormatException e2) {
                        // Otherwise store as string
                        newDoc.append(key, val);
                    }
                }
            }
        }

        try {
            col.replaceOne(filter, newDoc);
            loadCollection();
            statusLabel.setText("Document updated with _id = " + idVal);
        } catch (Exception e) {
            statusLabel.setText("Update failed: " + e.getMessage());
        }
    }



    private void deleteDocument() {
        if (database == null || collectionBox.getSelectedItem() == null) return;

        int row = table.getSelectedRow();
        if (row == -1) {
            statusLabel.setText("Select a row to delete.");
            return;
        }

        String colName = (String) collectionBox.getSelectedItem();
        MongoCollection<Document> col = database.getCollection(colName);

        Object idVal = table.getValueAt(row, 0);
        Document filter = new Document("_id",
                (idVal instanceof String && ObjectId.isValid((String)idVal))
                        ? new ObjectId((String)idVal)
                        : idVal);

        col.deleteOne(filter);
        loadCollection();
        statusLabel.setText("Document deleted.");
    }
}