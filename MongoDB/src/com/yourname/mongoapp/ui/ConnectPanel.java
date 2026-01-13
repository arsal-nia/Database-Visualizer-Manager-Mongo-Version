package com.yourname.mongoapp.ui;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class ConnectPanel extends JPanel {

    // --- New Custom Color Palette (Blue/Navy/Gray) ---
    private static final Color DEEP_NAVY = new Color(30, 52, 73);    // Primary Text/Button BG
    private static final Color MID_BLUE = new Color(51, 84, 114);     // Secondary Text/Borders
    private static final Color SLATE_GRAY = new Color(102, 127, 145);  // Hover/Focus
    private static final Color PALE_GRAY = new Color(225, 227, 230);    // Main Background

    static {
        setupLookAndFeel();
    }

    private JTextField txtURL;
    private JTextField txtDBName;
    private JLabel lblStatus;
    private MainFrame frameParent;

    public ConnectPanel(MainFrame parent) {
        this.frameParent = parent;

        setLayout(new BorderLayout());
        setBackground(PALE_GRAY);
        setBorder(new EmptyBorder(70, 70, 70, 70));

        JPanel formBox = createFormBox();

        add(formBox, BorderLayout.CENTER);
        add(Box.createVerticalStrut(50), BorderLayout.NORTH);
        add(Box.createVerticalStrut(50), BorderLayout.SOUTH);
    }

    // --- Helper method to create the visually contained form box ---
    private JPanel createFormBox() {
        JPanel panel = new RoundedPanel(new GridBagLayout(), 50, Color.WHITE);

         panel.setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitle = new JLabel("MONGO DB CONNECTOR", SwingConstants.CENTER); // 🎯 MODIFICATION: Better title text
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28)); // Slightly larger font
        lblTitle.setForeground(DEEP_NAVY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        gbc.gridy = 1;
        panel.add(Box.createVerticalStrut(20), gbc);

        gbc.gridwidth = 1;

        // Reset gridy to continue layout after the strut
        gbc.gridy = 2;

        // 4. URL Label and Text Field
        JLabel lblURL = new JLabel("MongoDB URL:");
        lblURL.setForeground(MID_BLUE);
        gbc.gridx = 0;
        panel.add(lblURL, gbc);

        txtURL = createStyledTextField("mongodb://localhost:27017");
        gbc.gridx = 1;
        panel.add(txtURL, gbc);

        // 5. DB Name Label and Text Field
        gbc.gridy = 3;
        JLabel lblDB = new JLabel("Database Name:");
        lblDB.setForeground(MID_BLUE);
        gbc.gridx = 0;
        panel.add(lblDB, gbc);

        txtDBName = createStyledTextField("testDB");
        gbc.gridx = 1;
        panel.add(txtDBName, gbc);

        // 6. Connect Button
        gbc.gridy = 4;
        JButton btnConnect = createStyledButton("Connect");
        btnConnect.addActionListener(e -> connectMongo());
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnConnect, gbc);

        // 7. Status Label
        gbc.gridy = 5;
        lblStatus = new JLabel(" Ready to connect", SwingConstants.CENTER); // Updated with initial icon
        lblStatus.setForeground(SLATE_GRAY);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lblStatus, gbc);

        return panel;
    }

    // --- Component Styling Helper Methods ---

    private JTextField createStyledTextField(String defaultText) {
        JTextField field = new JTextField(defaultText);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Aesthetic depth effect
        Color fieldBackground = PALE_GRAY.darker();

        Border restingBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SLATE_GRAY, 1, true),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );
        field.setBorder(restingBorder);

        field.setBackground(fieldBackground);
        field.setForeground(DEEP_NAVY);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(DEEP_NAVY, 2, true),
                        BorderFactory.createEmptyBorder(7, 7, 7, 7)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(restingBorder);
            }
        });
        return field;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(DEEP_NAVY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));

        button.addChangeListener(e -> {
            if (button.getModel().isRollover()) {
                button.setBackground(MID_BLUE);
            } else {
                button.setBackground(DEEP_NAVY);
            }
        });
        return button;
    }

    // --- L&F Setup ---
    private static void setupLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Could not set Nimbus L&F.");
        }
    }

    // --- Original Logic (with enhanced status messages) ---
    private void connectMongo() {
        try {
            MongoClient client = MongoClients.create(txtURL.getText().trim());
            MongoDatabase db = client.getDatabase(txtDBName.getText().trim());

            lblStatus.setText("<html> Connected to: <b>" + db.getName() + "</b></html>");
            lblStatus.setForeground(DEEP_NAVY);

            if (frameParent != null) {
                SwingUtilities.invokeLater(() -> frameParent.onConnected(db));
            }
        } catch (Exception e) {
            lblStatus.setText("<html> Connection failed! Check URL and logs.</html>");
            lblStatus.setForeground(Color.RED.darker());
        }
    }

    class RoundedPanel extends JPanel {
        private int arc;
        private Color fillColor;

        public RoundedPanel(LayoutManager layout, int arc, Color fillColor) {
            super(layout);
            this.arc = arc;
            this.fillColor = fillColor;
            setOpaque(false); // Crucial: make the JPanel transparent so paintComponent runs
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Draw the rounded background fill
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, width - 1, height - 1, arc, arc);

            g2.dispose();
        }
    }
}