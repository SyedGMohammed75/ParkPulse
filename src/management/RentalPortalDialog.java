import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RentalPortalDialog extends JDialog {
    private ParkingSlotDAO dao;
    private JTable rentalTable;
    private RentalTableModel tableModel;
    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;
    private JLabel locationLabel;
    
    public RentalPortalDialog(Frame parent, ParkingSlotDAO dao) {
        super(parent, "Rental Space Portal", true);
        this.dao = dao;
        setSize(900, 700);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        // Modern dialog styling
        setBackground(new Color(248, 250, 252));
        getContentPane().setBackground(new Color(248, 250, 252));
        
        initComponents();
        loadRentalSpaces();
    }
    
    // Helper method to create modern buttons with enhanced styling
    private JButton createModernButton(String text, Color bgColor, int width, int height) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, bgColor,
                    0, getHeight(), bgColor.darker()
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Add subtle shadow
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fillRoundRect(2, 2, getWidth(), getHeight(), 20, 20);
                
                // Redraw button on top
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 20, 20);
                
                // Add border
                g2d.setColor(bgColor.brighter());
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                
                g2d.dispose();
                
                // Paint text
                super.paintComponent(g);
            }
        };
        
        button.setForeground(Color.WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(width, height));
        button.setFocusPainted(false);
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        
        return button;
    }
    
    // Legacy method for backward compatibility
    private JButton createVisibleButton(String text, Color bgColor, int width, int height) {
        return createModernButton(text, bgColor, width, height);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Modern Header with Gradient
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(138, 43, 226),
                    0, getHeight(), new Color(75, 0, 130)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 80));
        
        JLabel headerLabel = new JLabel("🏠 Rental Space Portal", SwingConstants.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Add subtle shadow effect
        headerLabel.putClientProperty("html.disable", Boolean.TRUE);
        headerPanel.add(headerLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content with modern background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create subtle background pattern
                g2d.setColor(new Color(255, 255, 255, 50));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        mainPanel.setOpaque(false);
        
        // Modern Info Card
        JPanel infoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create subtle gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(248, 250, 252),
                    0, getHeight(), new Color(241, 245, 249)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Add subtle border
                g2d.setColor(new Color(226, 232, 240));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                
                g2d.dispose();
            }
        };
        infoPanel.setLayout(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel infoTitle = new JLabel("💡 How it works");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        infoTitle.setForeground(new Color(51, 65, 85));
        infoTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JLabel infoLabel = new JLabel("<html><div style='line-height: 1.6; color: #475569;'>" +
            "✨ <b>Offer your free parking space</b> for rent to other users<br>" +
            "💰 <b>Set your own rental price</b> per hour<br>" +
            "🎯 <b>Earn money</b> from your unused parking space<br>" +
            "🎨 Rental spaces are shown in <span style='color: #EC4899; font-weight: bold;'>pink color</span> on the parking grid" +
            "</div></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        infoPanel.add(infoTitle, BorderLayout.NORTH);
        infoPanel.add(infoLabel, BorderLayout.CENTER);
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        
        // Modern Table Styling
        tableModel = new RentalTableModel();
        rentalTable = new JTable(tableModel);
        rentalTable.setRowHeight(40);
        rentalTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rentalTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        rentalTable.getTableHeader().setBackground(new Color(248, 250, 252));
        rentalTable.getTableHeader().setForeground(new Color(51, 65, 85));
        rentalTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rentalTable.setSelectionBackground(new Color(219, 234, 254));
        rentalTable.setSelectionForeground(new Color(30, 64, 175));
        rentalTable.setGridColor(new Color(226, 232, 240));
        rentalTable.setShowGrid(true);
        rentalTable.setIntercellSpacing(new Dimension(0, 1));
        
        // Custom table header renderer for modern look
        rentalTable.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                return this;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(rentalTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10),
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                "📋 Available Rental Spaces",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(51, 65, 85)
            )
        ));
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Modern Button Panel
        JPanel buttonPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create subtle background
                g2d.setColor(new Color(248, 250, 252));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.dispose();
            }
        };
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton addRentalButton = createModernButton("➕ Add Rental Space", new Color(34, 197, 94), 160, 40);
        addRentalButton.addActionListener(e -> showAddRentalDialog());
        
        JButton removeRentalButton = createModernButton("🗑️ Remove Selected", new Color(239, 68, 68), 160, 40);
        removeRentalButton.addActionListener(e -> removeSelectedRental());
        
        JButton refreshButton = createModernButton("🔄 Refresh", new Color(59, 130, 246), 120, 40);
        refreshButton.addActionListener(e -> loadRentalSpaces());
        
        JButton closeButton = createModernButton("❌ Close", new Color(107, 114, 128), 120, 40);
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(addRentalButton);
        buttonPanel.add(removeRentalButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void showAddRentalDialog() {
        JDialog addDialog = new JDialog(this, "Add Rental Space", true);
        addDialog.setSize(500, 450);
        addDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Slot selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Select Slot:"), gbc);
        
        gbc.gridx = 1;
        JComboBox<String> slotCombo = new JComboBox<>();
        for (int f = 1; f <= 4; f++) {
            for (SlotData slot : dao.getSlotsForFloor(f)) {
                if ("FREE".equals(slot.getStatus())) {
                    slotCombo.addItem(slot.getSlotName());
                }
            }
        }
        panel.add(slotCombo, gbc);
        
        // Owner name
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Owner Name:"), gbc);
        
        gbc.gridx = 1;
        JTextField ownerField = new JTextField(15);
        panel.add(ownerField, gbc);
        
        // Rental price
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Price per Hour ($):"), gbc);
        
        gbc.gridx = 1;
        JTextField priceField = new JTextField("5.00", 15);
        panel.add(priceField, gbc);
        
        // Location picker
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Location:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JPanel locationPanel = new JPanel(new BorderLayout(5, 0));
        locationPanel.setPreferredSize(new Dimension(250, 35));
        
        locationLabel = new JLabel("Not set - Click to pick location");
        locationLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        locationLabel.setOpaque(true);
        locationLabel.setBackground(Color.WHITE);
        
        JButton locationButton = createVisibleButton("📍 Pick Location", new Color(70, 130, 180), 120, 30);
        locationButton.addActionListener(e -> {
            showInteractiveMapPicker((lat, lon) -> {
                selectedLatitude = lat;
                selectedLongitude = lon;
                locationLabel.setText(String.format("%.4f, %.4f", lat, lon));
                locationLabel.setForeground(Color.BLUE);
            });
        });
        
        locationPanel.add(locationLabel, BorderLayout.CENTER);
        locationPanel.add(locationButton, BorderLayout.EAST);
        panel.add(locationPanel, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton saveButton = createVisibleButton("Save", new Color(50, 205, 50), 100, 35);
        saveButton.addActionListener(e -> {
            try {
                String slotName = (String) slotCombo.getSelectedItem();
                String owner = ownerField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                
                if (slotName == null || owner.isEmpty()) {
                    JOptionPane.showMessageDialog(addDialog, "Please fill in all fields!");
                    return;
                }
                if (price <= 0) {
                    JOptionPane.showMessageDialog(addDialog, "Price per hour must be greater than 0!");
                    return;
                }
                
                int slotId = findSlotIdByName(slotName);
                if (slotId == -1) {
                    JOptionPane.showMessageDialog(addDialog, "Slot not found!");
                    return;
                }
                
                dao.createRentalSpace(slotId, owner, price, selectedLatitude, selectedLongitude);
                JOptionPane.showMessageDialog(addDialog, "Rental space created successfully!");
                addDialog.dispose();
                loadRentalSpaces();
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addDialog, "Please enter a valid price!");
            }
        });
        
        JButton cancelButton = createVisibleButton("Cancel", new Color(128, 128, 128), 100, 35);
        cancelButton.addActionListener(e -> addDialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        addDialog.add(panel);
        addDialog.setVisible(true);
    }
    
    private void showInteractiveMapPicker(java.util.function.BiConsumer<Double, Double> callback) {
        Object[] options = {"🌍 Open Interactive Map", "📝 Manual Entry", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
            "<html><div style='text-align: center; padding: 20px;'>" +
            "<h3>📍 Pick Location</h3>" +
            "<p>How would you like to select a location?</p>" +
            "<p><b>Open Interactive Map:</b> Opens LocationPicker.html in your browser<br>" +
            "where you can click on the map to select coordinates.</p>" +
            "<p><b>Manual Entry:</b> Enter coordinates directly or use quick-select buttons.</p>" +
            "</div></html>",
            "Location Picker",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);
        
        if (choice == 0) { // Open in browser
            try {
                java.io.File htmlFile = new java.io.File("resources/LocationPicker.html");
                if (!htmlFile.exists()) {
                    htmlFile = new java.io.File("LocationPicker.html");
                }
                if (htmlFile.exists()) {
                    java.awt.Desktop.getDesktop().browse(htmlFile.toURI());
                    showCoordinateEntryAfterMap(callback); // Now reads from clipboard
                } else {
                    JOptionPane.showMessageDialog(this,
                        "LocationPicker.html not found in resources/ or project directory. Using manual entry instead.");
                    showLocationPicker(callback);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Could not open map in browser. Using manual entry instead.");
                showLocationPicker(callback);
            }
        } else if (choice == 1) { // Manual entry
            showLocationPicker(callback);
        }
    }
    
    private void showCoordinateEntryAfterMap(java.util.function.BiConsumer<Double, Double> callback) {
        JDialog waitDialog = new JDialog(this, "Waiting for Location Selection", true);
        waitDialog.setSize(500, 300);
        waitDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        JLabel instructionsLabel = new JLabel("<html><div style='text-align: center;'>" +
            "<h3>📍 Interactive Map Open!</h3>" +
            "<p style='font-size: 14px;'>1. Click on the map in your browser to select a location</p>" +
            "<p style='font-size: 14px;'>2. Coordinates will be <b>automatically copied</b> to clipboard</p>" +
            "<p style='font-size: 14px;'>3. Click 'Get from Clipboard' below</p>" +
            "<p style='color: #666;'>Or manually enter coordinates using 'Manual Entry'</p>" +
            "</div></html>");
        panel.add(instructionsLabel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton checkClipboardButton = createVisibleButton("✓ Get from Clipboard", new Color(50, 205, 50), 180, 40);
        checkClipboardButton.addActionListener(e -> {
            try {
                java.awt.datatransfer.Clipboard clipboard = 
                    Toolkit.getDefaultToolkit().getSystemClipboard();
                java.awt.datatransfer.Transferable contents = clipboard.getContents(null);
                
                if (contents != null && contents.isDataFlavorSupported(
                    java.awt.datatransfer.DataFlavor.stringFlavor)) {
                    
                    String clipboardText = (String) contents.getTransferData(
                        java.awt.datatransfer.DataFlavor.stringFlavor);
                    
                    String[] parts = clipboardText.trim().split(",");
                    if (parts.length == 2) {
                        double lat = Double.parseDouble(parts[0].trim());
                        double lon = Double.parseDouble(parts[1].trim());
                        
                        if ((lat >= -90 && lat <= 90) && (lon >= -180 && lon <= 180)) {
                            callback.accept(lat, lon);
                            waitDialog.dispose();
                            return;
                        } else {
                            JOptionPane.showMessageDialog(waitDialog, 
                                "Invalid coordinates in clipboard. Please try again.");
                            return;
                        }
                    }
                }
                
                JOptionPane.showMessageDialog(waitDialog, 
                    "No valid coordinates found in clipboard.\n\n" +
                    "Make sure you:\n" +
                    "1. Clicked on the map in your browser\n" +
                    "2. The coordinates were copied automatically\n" +
                    "3. Then clicked this button");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(waitDialog, 
                    "Could not read from clipboard. Please use manual entry.\n\n" +
                    "Error: " + ex.getMessage());
            }
        });
        
        JButton manualButton = createVisibleButton("📝 Manual Entry", new Color(70, 130, 180), 140, 40);
        manualButton.addActionListener(e -> {
            waitDialog.dispose();
            showLocationPicker(callback);
        });
        
        buttonPanel.add(checkClipboardButton);
        buttonPanel.add(manualButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        waitDialog.add(panel);
        waitDialog.setVisible(true);
    }
    
    private void showLocationPicker(java.util.function.BiConsumer<Double, Double> callback) {
        JDialog locationDialog = new JDialog(this, "Enter Location", true);
        locationDialog.setSize(400, 300);
        locationDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Latitude
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Latitude:"), gbc);
        
        gbc.gridx = 1;
        JTextField latField = new JTextField("28.6139", 15); // Default to Delhi
        panel.add(latField, gbc);
        
        // Longitude
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Longitude:"), gbc);
        
        gbc.gridx = 1;
        JTextField lonField = new JTextField("77.2090", 15); // Default to Delhi
        panel.add(lonField, gbc);
        
        // Quick location buttons
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Quick Locations:"), gbc);
        
        gbc.gridy = 3;
        JPanel quickPanel = new JPanel(new FlowLayout());
        
        JButton delhiBtn = createVisibleButton("Delhi", new Color(70, 130, 180), 80, 25);
        delhiBtn.addActionListener(e -> {
            latField.setText("28.6139");
            lonField.setText("77.2090");
        });
        
        JButton mumbaiBtn = createVisibleButton("Mumbai", new Color(70, 130, 180), 80, 25);
        mumbaiBtn.addActionListener(e -> {
            latField.setText("19.0760");
            lonField.setText("72.8777");
        });
        
        JButton bangaloreBtn = createVisibleButton("Bangalore", new Color(70, 130, 180), 80, 25);
        bangaloreBtn.addActionListener(e -> {
            latField.setText("12.9716");
            lonField.setText("77.5946");
        });
        
        quickPanel.add(delhiBtn);
        quickPanel.add(mumbaiBtn);
        quickPanel.add(bangaloreBtn);
        panel.add(quickPanel, gbc);
        
        // Buttons
        gbc.gridy = 4;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton okButton = createVisibleButton("OK", new Color(50, 205, 50), 80, 30);
        okButton.addActionListener(e -> {
            try {
                double lat = Double.parseDouble(latField.getText());
                double lon = Double.parseDouble(lonField.getText());
                
                if (lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180) {
                    callback.accept(lat, lon);
                    locationDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(locationDialog, "Invalid coordinates!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(locationDialog, "Please enter valid numbers!");
            }
        });
        
        JButton cancelButton = createVisibleButton("Cancel", new Color(128, 128, 128), 80, 30);
        cancelButton.addActionListener(e -> locationDialog.dispose());
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        locationDialog.add(panel);
        locationDialog.setVisible(true);
    }
    
    private void removeSelectedRental() {
        int selectedRow = rentalTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a rental space to remove!");
            return;
        }
        
        SlotData rental = tableModel.getRentalAt(selectedRow);
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove rental space " + rental.getSlotName() + "?",
            "Confirm Removal", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            dao.removeRentalSpace(rental.getSlotId());
            loadRentalSpaces();
        }
    }
    
    private void loadRentalSpaces() {
        List<SlotData> rentals = dao.getRentalSpaces();
        tableModel.setRentals(rentals);
    }
    
    private int findSlotIdByName(String slotName) {
        List<SlotData> allSlots = dao.getAllSlots();
        for (SlotData slot : allSlots) {
            if (slot.getSlotName().equals(slotName)) {
                return slot.getSlotId();
            }
        }
        return -1;
    }
    
    public static void showRentalPortal(Component parent, ParkingSlotDAO dao) {
        RentalPortalDialog dialog = new RentalPortalDialog((Frame) SwingUtilities.getWindowAncestor(parent), dao);
        dialog.setVisible(true);
    }
}

class RentalTableModel extends javax.swing.table.AbstractTableModel {
    private java.util.List<SlotData> rentals = new java.util.ArrayList<>();
    private String[] columnNames = {"🅿️ Slot", "🏢 Floor", "👤 Owner", "💰 Price/Hour", "📍 Location", "📊 Status"};
    
    public void setRentals(java.util.List<SlotData> rentals) {
        this.rentals = rentals;
        fireTableDataChanged();
    }
    
    @Override
    public int getRowCount() { return rentals.size(); }
    
    @Override
    public int getColumnCount() { return columnNames.length; }
    
    @Override
    public String getColumnName(int col) { return columnNames[col]; }
    
    @Override
    public Object getValueAt(int row, int col) {
        SlotData rental = rentals.get(row);
        switch (col) {
            case 0: return "🅿️ " + rental.getSlotName();
            case 1: return "🏢 Floor " + rental.getFloor();
            case 2: return "👤 " + rental.getRentalOwner();
            case 3: return "💰 $" + String.format("%.2f", rental.getRentalPrice());
            case 4: 
                if (rental.getLatitude() != 0.0 || rental.getLongitude() != 0.0) {
                    return "📍 " + String.format("%.4f, %.4f", rental.getLatitude(), rental.getLongitude());
                }
                return "📍 Not set";
            case 5: 
                String status = rental.getStatus();
                switch (status) {
                    case "RENTAL": return "📊 🟡 Rental";
                    case "OCCUPIED": return "📊 🔴 Occupied";
                    case "FREE": return "📊 🟢 Free";
                    default: return "📊 " + status;
                }
            default: return "";
        }
    }
    
    public SlotData getRentalAt(int row) {
        return rentals.get(row);
    }
}