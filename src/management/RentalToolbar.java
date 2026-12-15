import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class RentalToolbar extends JPanel {
    private final ParkingSlotDAO dao;
    private final JPanel rentalSlotsPanel;
    private final JScrollPane scrollPane;
    private final Runnable refreshCallback;
    
    public RentalToolbar(ParkingSlotDAO dao, Runnable refreshCallback) {
        this.dao = dao;
        this.refreshCallback = refreshCallback;
        
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("🏠 Rental Spaces"));
        setPreferredSize(new Dimension(0, 120));
        setBackground(new Color(250, 250, 250));
        
        // Header with add button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(138, 43, 226));
        
        JLabel titleLabel = new JLabel("  Rental Spaces", SwingConstants.LEFT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton addRentalButton = new JButton("+ Add Rental");
        addRentalButton.setBackground(new Color(50, 205, 50));
        addRentalButton.setForeground(Color.WHITE);
        addRentalButton.setFont(new Font("Arial", Font.BOLD, 11));
        addRentalButton.setPreferredSize(new Dimension(100, 25));
        addRentalButton.addActionListener(this::showAddRentalDialog);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(addRentalButton, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);
        
        // Rental slots panel with horizontal scroll
        rentalSlotsPanel = new JPanel();
        rentalSlotsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        rentalSlotsPanel.setBackground(Color.WHITE);
        
        scrollPane = new JScrollPane(rentalSlotsPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
        
        // Info panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(240, 248, 255));
        JLabel infoLabel = new JLabel("💡 Rental spaces are managed here separately from the parking grid");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        infoLabel.setForeground(new Color(70, 70, 70));
        infoPanel.add(infoLabel);
        add(infoPanel, BorderLayout.SOUTH);
        
        loadRentalSpaces();
        
        // Listen for data changes
        AppEvents.addListener(this::loadRentalSpaces);
    }
    
    private void loadRentalSpaces() {
        SwingUtilities.invokeLater(() -> {
            rentalSlotsPanel.removeAll();
            List<SlotData> rentalSpaces = dao.getRentalSpaces();
            
            if (rentalSpaces.isEmpty()) {
                JLabel emptyLabel = new JLabel("No rental spaces available. Click '+ Add Rental' to create one.");
                emptyLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                emptyLabel.setForeground(Color.GRAY);
                rentalSlotsPanel.add(emptyLabel);
            } else {
                for (SlotData rental : rentalSpaces) {
                    RentalSlotCard card = new RentalSlotCard(rental, dao, this::loadRentalSpaces);
                    rentalSlotsPanel.add(card);
                }
            }
            
            rentalSlotsPanel.revalidate();
            rentalSlotsPanel.repaint();
        });
    }
    
    private void showAddRentalDialog(ActionEvent e) {
        JDialog addDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Rental Space", true);
        addDialog.setSize(450, 350);
        addDialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Create New Rental Space");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(138, 43, 226));
        panel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // Floor selection
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Floor:"), gbc);
        
        gbc.gridx = 1;
        JComboBox<String> floorCombo = new JComboBox<>();
        for (int i = 1; i <= 4; i++) {
            floorCombo.addItem("Floor " + i);
        }
        panel.add(floorCombo, gbc);
        
        // Slot selection
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Available Slot:"), gbc);
        
        gbc.gridx = 1;
        JComboBox<String> slotCombo = new JComboBox<>();
        updateAvailableSlots(slotCombo, 1); // Default to floor 1
        panel.add(slotCombo, gbc);
        
        // Update slots when floor changes
        floorCombo.addActionListener(ev -> {
            int selectedFloor = floorCombo.getSelectedIndex() + 1;
            updateAvailableSlots(slotCombo, selectedFloor);
        });
        
        // Owner name
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Owner Name:"), gbc);
        
        gbc.gridx = 1;
        JTextField ownerField = new JTextField(15);
        panel.add(ownerField, gbc);
        
        // Rental price
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Price per Hour ($):"), gbc);
        
        gbc.gridx = 1;
        JTextField priceField = new JTextField("5.00", 15);
        panel.add(priceField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Description:"), gbc);
        
        gbc.gridx = 1;
        JTextArea descArea = new JTextArea(3, 15);
        descArea.setBorder(BorderFactory.createLoweredBevelBorder());
        descArea.setText("Premium parking space available for rent");
        JScrollPane descScroll = new JScrollPane(descArea);
        panel.add(descScroll, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton createButton = new JButton("Create Rental");
        createButton.setBackground(new Color(50, 205, 50));
        createButton.setForeground(Color.WHITE);
        createButton.setFont(new Font("Arial", Font.BOLD, 12));
        createButton.addActionListener(ev -> {
            try {
                String slotName = (String) slotCombo.getSelectedItem();
                String owner = ownerField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                
                if (owner.isEmpty()) {
                    JOptionPane.showMessageDialog(addDialog, "Please enter owner name.");
                    return;
                }
                
                if (slotName == null) {
                    JOptionPane.showMessageDialog(addDialog, "No available slots on selected floor.");
                    return;
                }
                
                // Find slot ID from slot name
                int slotId = findSlotIdByName(slotName);
                if (slotId > 0) {
                    // Create rental space with default location (0.0, 0.0) - can be updated later
                    dao.createRentalSpace(slotId, owner, price, 0.0, 0.0);
                    JOptionPane.showMessageDialog(addDialog, "Rental space created successfully!");
                    addDialog.dispose();
                    loadRentalSpaces();
                    if (refreshCallback != null) {
                        refreshCallback.run();
                    }
                } else {
                    JOptionPane.showMessageDialog(addDialog, "Slot not found.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addDialog, "Please enter a valid price.");
            }
        });
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(new Color(128, 128, 128));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 12));
        cancelButton.addActionListener(ev -> addDialog.dispose());
        
        buttonPanel.add(createButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        addDialog.add(panel);
        addDialog.setVisible(true);
    }
    
    private void updateAvailableSlots(JComboBox<String> slotCombo, int floor) {
        slotCombo.removeAllItems();
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        
        for (SlotData slot : slots) {
            if (slot.isFree() && !slot.isCharging() && !slot.isRental()) {
                slotCombo.addItem(slot.getSlotName());
            }
        }
        
        if (slotCombo.getItemCount() == 0) {
            slotCombo.addItem("No available slots");
        }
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
}

// Individual rental slot card component
class RentalSlotCard extends JPanel {
    private final SlotData rental;
    private final ParkingSlotDAO dao;
    private final Runnable refreshCallback;
    
    public RentalSlotCard(SlotData rental, ParkingSlotDAO dao, Runnable refreshCallback) {
        this.rental = rental;
        this.dao = dao;
        this.refreshCallback = refreshCallback;
        
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(180, 80));
        setBorder(BorderFactory.createRaisedBevelBorder());
        setBackground(new Color(255, 105, 180, 100)); // Light pink
        
        // Main info panel
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 2, 2));
        infoPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(rental.getSlotName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        JLabel ownerLabel = new JLabel("Owner: " + rental.getRentalOwner(), SwingConstants.CENTER);
        ownerLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        
        JLabel priceLabel = new JLabel("$" + String.format("%.2f", rental.getRentalPrice()) + "/hr", SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 11));
        priceLabel.setForeground(new Color(0, 100, 0));
        
        infoPanel.add(nameLabel);
        infoPanel.add(ownerLabel);
        infoPanel.add(priceLabel);
        
        add(infoPanel, BorderLayout.CENTER);
        
        // Status indicator
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 2));
        statusPanel.setOpaque(false);
        
        JLabel statusLabel = new JLabel();
        if (rental.isOccupied()) {
            statusLabel.setText("🚗 OCCUPIED");
            statusLabel.setForeground(Color.RED);
        } else if (rental.isReserved()) {
            statusLabel.setText("🔒 RESERVED");
            statusLabel.setForeground(Color.ORANGE);
        } else {
            statusLabel.setText("✅ AVAILABLE");
            statusLabel.setForeground(new Color(0, 150, 0));
        }
        statusLabel.setFont(new Font("Arial", Font.BOLD, 9));
        statusPanel.add(statusLabel);
        
        add(statusPanel, BorderLayout.SOUTH);
        
        // Click handler for rental management
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                showRentalActions();
            }
        });
        
        // Hover effect
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                setBackground(new Color(255, 105, 180, 150));
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                setBackground(new Color(255, 105, 180, 100));
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
    }
    
    private void showRentalActions() {
        String[] options = {"Vehicle Entry", "Vehicle Exit", "View Details", "Remove Rental"};
        
        String choice = (String) JOptionPane.showInputDialog(
                this, "Choose action for " + rental.getSlotName(), "Rental Actions",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        
        if (choice == null) return;
        
        switch (choice) {
            case "Vehicle Entry":
                handleVehicleEntry();
                break;
            case "Vehicle Exit":
                handleVehicleExit();
                break;
            case "View Details":
                showRentalDetails();
                break;
            case "Remove Rental":
                handleRemoveRental();
                break;
        }
    }
    
    private void handleVehicleEntry() {
        if (rental.isOccupied()) {
            JOptionPane.showMessageDialog(this, "Rental space is already occupied.");
            return;
        }
        
        String vehicle = JOptionPane.showInputDialog(this, "Enter Vehicle Number:");
        if (vehicle == null || vehicle.trim().isEmpty()) return;
        
        String ticket = java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        dao.assignVehicle(rental.getSlotId(), vehicle.trim(), ticket);
        
        // Show payment dialog
        String paymentChoice = PaymentDialog.showPaymentDialog(this, rental.getSlotName(), rental.getRentalPrice());
        if (!"CANCELLED".equals(paymentChoice)) {
            dao.updatePaymentStatus(rental.getSlotId(), paymentChoice);
        }
        
        JOptionPane.showMessageDialog(this, "Vehicle entered rental space.\nTicket ID: " + ticket);
        refreshCallback.run();
    }
    
    private void handleVehicleExit() {
        if (!rental.isOccupied()) {
            JOptionPane.showMessageDialog(this, "Rental space is not occupied.");
            return;
        }
        
        String ticket = JOptionPane.showInputDialog(this, "Enter Ticket ID:");
        if (ticket == null || ticket.trim().isEmpty()) return;
        
        boolean ok = dao.releaseVehicle(rental.getSlotId(), ticket.trim());
        JOptionPane.showMessageDialog(this, ok ? "Vehicle exited." : "Invalid Ticket ID.");
        refreshCallback.run();
    }
    
    private void showRentalDetails() {
        String details = "Rental Space Details\n\n" +
                        "Slot: " + rental.getSlotName() + "\n" +
                        "Floor: " + rental.getFloor() + "\n" +
                        "Owner: " + rental.getRentalOwner() + "\n" +
                        "Price: $" + String.format("%.2f", rental.getRentalPrice()) + " per hour\n" +
                        "Status: " + rental.getStatus() + "\n";
        
        if (rental.isOccupied()) {
            details += "Vehicle: " + rental.getVehicleNumber() + "\n" +
                      "Ticket: " + rental.getTicketId() + "\n" +
                      "Payment: " + rental.getPaymentStatus();
        }
        
        JOptionPane.showMessageDialog(this, details, "Rental Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void handleRemoveRental() {
        if (rental.isOccupied()) {
            JOptionPane.showMessageDialog(this, "Cannot remove rental space while occupied.");
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove rental space " + rental.getSlotName() + "?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            dao.removeRentalSpace(rental.getSlotId());
            JOptionPane.showMessageDialog(this, "Rental space removed.");
            refreshCallback.run();
        }
    }
}
