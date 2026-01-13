package com.yourname.mongoapp.ui;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer; // For robust table header styling
import javax.swing.text.JTextComponent; // For styleField method
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class ViewPanel extends JPanel {

    // --- DARK BLUE/GRAY THEME COLORS ---
    private static final Color PRIMARY_BG = new Color(28, 48, 74);
    private static final Color SECONDARY_BG = new Color(43, 74, 111);
    private static final Color FONT_LIGHT = new Color(217, 217, 217);
    private static final Color LIST_FIELD_BG = new Color(20, 35, 55);
    private static final Color GRID_COLOR = new Color(60, 90, 120);
    private static final Color BTN_HOVER = new Color(60, 100, 145);
    private static final Color SELECTION_BG = new Color(55, 85, 125);

    private MongoDatabase database;
    private CardLayout cardLayout;
    private JPanel mainContainer;

    private JList<String> collectionList;
    private JList<String> fieldList;
    private JTable table;
    private DefaultTableModel tableModel;
    private JScrollPane tableScroll;
    private JPanel bottomPanel;
    private JComboBox<String> rowLimitBox;
    private JButton loadBtn, backBtn, loadFieldsBtn, exportBtn;
    private JTextField searchBox;
    private JLabel statusLabel;
    private DataResult currentData;

    public ViewPanel(CardLayout cl, JPanel container) {
        this.cardLayout = cl;
        this.mainContainer = container;
        setLayout(new BorderLayout());
        setBackground(PRIMARY_BG);

        initLeftPanel();
        initCenterTable();
        initBottomPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, bottomPanel);
        splitPane.setResizeWeight(0.7);
        splitPane.setOneTouchExpandable(true);
        splitPane.setBackground(PRIMARY_BG);
        add(splitPane, BorderLayout.CENTER);
    }

    public void setDatabase(MongoDatabase db) {
        this.database = db;
        if (db != null) {
            DefaultListModel<String> model = new DefaultListModel<>();
            for (String name : db.listCollectionNames()) model.addElement(name);
            collectionList.setModel(model);
        }
    }

    private void initLeftPanel() {
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setPreferredSize(new Dimension(250, 400));
        leftPanel.setBackground(SECONDARY_BG);

        collectionList = new JList<>();
        styleJList(collectionList);
        JScrollPane collectionScroll = new JScrollPane(collectionList);
        styleScrollPane(collectionScroll);
        TitledBorder colBorder = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(GRID_COLOR), "Collections");
        styleTitledBorder(colBorder);
        collectionScroll.setBorder(colBorder);

        fieldList = new JList<>();
        styleJList(fieldList);
        JScrollPane fieldScroll = new JScrollPane(fieldList);
        styleScrollPane(fieldScroll);
        TitledBorder fieldBorder = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(GRID_COLOR), "Fields");
        styleTitledBorder(fieldBorder);
        fieldScroll.setBorder(fieldBorder);

        loadFieldsBtn = styledButton("Load Fields");
        loadFieldsBtn.addActionListener(e -> loadFields());

        leftPanel.add(collectionScroll, BorderLayout.NORTH);
        leftPanel.add(fieldScroll, BorderLayout.CENTER);
        leftPanel.add(loadFieldsBtn, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);
    }

    private void initCenterTable() {
        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);
        styleJTable(table);
        tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(PRIMARY_BG);
    }

    private void initBottomPanel() {
        bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBackground(SECONDARY_BG);

        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(SECONDARY_BG);

        rowLimitBox = new JComboBox<>(new String[]{"10", "50", "All"});
        styleComboBox(rowLimitBox);

        loadBtn = styledButton("Load Data");
        loadBtn.addActionListener(e -> loadData());

        exportBtn = styledButton("Export CSV");
        exportBtn.addActionListener(e -> exportToCSV());

        backBtn = styledButton("Back");
        backBtn.addActionListener(e -> cardLayout.show(mainContainer, "MainMenu"));

        JLabel rowsLabel = new JLabel("Rows:");
        rowsLabel.setForeground(FONT_LIGHT);

        searchBox = new JTextField(15);
        styleField(searchBox);
        JButton searchBtn = styledButton("Search");
        searchBtn.addActionListener(e -> searchTable());

        controlPanel.add(rowsLabel);
        controlPanel.add(rowLimitBox);
        controlPanel.add(loadBtn);
        controlPanel.add(exportBtn);
        controlPanel.add(searchBox);
        controlPanel.add(searchBtn);
        controlPanel.add(backBtn);

        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(FONT_LIGHT);

        bottomPanel.add(controlPanel, BorderLayout.NORTH);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
    }

    // ------------------- STYLING HELPERS -------------------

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

    private void styleField(JTextComponent f) {
        f.setBackground(LIST_FIELD_BG);
        f.setForeground(FONT_LIGHT);
        f.setCaretColor(FONT_LIGHT);
        f.setBorder(BorderFactory.createLineBorder(GRID_COLOR));
    }

    private void styleJList(JList<String> list) {
        list.setBackground(LIST_FIELD_BG);
        list.setForeground(FONT_LIGHT);
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.getViewport().setBackground(LIST_FIELD_BG);
        sp.setBorder(BorderFactory.createLineBorder(GRID_COLOR));
    }

    private void styleTitledBorder(TitledBorder border) {
        border.setTitleColor(FONT_LIGHT);
        border.setBorder(BorderFactory.createLineBorder(GRID_COLOR));
    }

    private void styleJTable(JTable t) {
        t.setBackground(LIST_FIELD_BG);
        t.setForeground(FONT_LIGHT);
        t.setGridColor(GRID_COLOR);
        t.setSelectionBackground(SELECTION_BG);
        t.setSelectionForeground(FONT_LIGHT);

        t.getTableHeader().setBackground(SECONDARY_BG);
        t.getTableHeader().setForeground(FONT_LIGHT);
        t.getTableHeader().setOpaque(true);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(SECONDARY_BG);
        headerRenderer.setForeground(FONT_LIGHT);
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        t.getTableHeader().setDefaultRenderer(headerRenderer);
    }

    // ------------------- ACTIONS -------------------

    private void loadFields() {
        String col = collectionList.getSelectedValue();
        if (col == null) {
            JOptionPane.showMessageDialog(this, "Select a collection first.");
            return;
        }
        MongoCollection<Document> collection = database.getCollection(col);
        Document first = collection.find().first();
        if (first == null) {
            fieldList.setListData(new String[]{});
            return;
        }
        List<String> fields = new ArrayList<>(first.keySet());
        fieldList.setListData(fields.toArray(new String[0]));
    }

    private void loadData() {
        String colName = collectionList.getSelectedValue();
        if (colName == null) {
            JOptionPane.showMessageDialog(this, "Select a collection first.");
            return;
        }
        List<String> selectedFields = fieldList.getSelectedValuesList();
        int limit = rowLimitBox.getSelectedItem().equals("All") ? Integer.MAX_VALUE
                : Integer.parseInt((String) rowLimitBox.getSelectedItem());
        MongoCollection<Document> collection = database.getCollection(colName);

        FindIterable<Document> docs = collection.find().limit(limit);
        currentData = new DataResult(selectedFields.isEmpty() ? null : selectedFields, docs);
        updateTable(currentData);
        statusLabel.setText("Loaded collection: " + colName);
    }

    private void updateTable(DataResult data) {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);

        for (String col : data.columnNames) tableModel.addColumn(col);

        for (Document doc : data.rows) {
            Vector<Object> row = new Vector<>();
            for (String key : data.columnNames) {
                row.add(doc.get(key));
            }
            tableModel.addRow(row);
        }
    }

    private void searchTable() {
        if (currentData == null) return;
        String keyword = searchBox.getText().trim().toLowerCase();
        if (keyword.isEmpty()) return;

        List<Document> filtered = new ArrayList<>();
        for (Document doc : currentData.rows) {
            for (String col : currentData.columnNames) {
                Object val = doc.get(col);
                if (val != null && val.toString().toLowerCase().contains(keyword)) {
                    filtered.add(doc);
                    break;
                }
            }
        }
        updateTable(new DataResult(currentData.columnNames, filtered));
        statusLabel.setText("Search results for: \"" + keyword + "\"");
    }

    private void exportToCSV() {
        if (currentData == null || currentData.rows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No data to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new File(chooser.getSelectedFile().getAbsolutePath()))) {
                for (int i = 0; i < currentData.columnNames.size(); i++) {
                    pw.print(currentData.columnNames.get(i));
                    if (i < currentData.columnNames.size() - 1) pw.print(",");
                }
                pw.println();
                for (Document doc : currentData.rows) {
                    for (int i = 0; i < currentData.columnNames.size(); i++) {
                        String val = doc.get(currentData.columnNames.get(i)) != null
                                ? doc.get(currentData.columnNames.get(i)).toString() : "";
                        if (val.contains(",") || val.contains("\"")) val = "\"" + val.replace("\"", "\"\"") + "\"";
                        pw.print(val);
                        if (i < currentData.columnNames.size() - 1) pw.print(",");
                    }
                    pw.println();
                }
                statusLabel.setText("Data exported successfully.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error exporting CSV: " + e.getMessage());
            }
        }
    }

    // ------------------ DATA RESULT ------------------
    private static class DataResult {
        List<String> columnNames;
        List<Document> rows;

        public DataResult(List<String> selectedColumns, Iterable<Document> documents) {
            rows = new ArrayList<>();
            columnNames = new ArrayList<>();
            for (Document doc : documents) {
                rows.add(doc);
                if (columnNames.isEmpty()) {
                    if (selectedColumns != null && !selectedColumns.isEmpty()) columnNames.addAll(selectedColumns);
                    else columnNames.addAll(doc.keySet());
                }
            }
        }

        public DataResult(List<String> columns, List<Document> docs) {
            this.columnNames = columns;
            this.rows = docs;
        }
    }
}
