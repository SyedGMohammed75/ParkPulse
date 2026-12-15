import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Clean, Simple, and Highly Interactive Parking Grid
 * Features: Uncluttered design, big touch-friendly buttons, clear interactions
 */
public class CleanParkingGrid extends JPanel {
    private final ParkingSlotDAO dao;
    private final int floor;
    private final Runnable listener = this::reload;
    
    // Design constants for clean layout
    private static final int SLOT_SIZE = 100;
    private static final int SLOT_SPACING = 15;
    private static final int GRID_PADDING = 30;
    private static final int COLUMNS = 6;
    
    // Modern color scheme
    private static final Color BACKGROUND_COLOR = new Color(248, 250, 252);
    private static final Color FREE_COLOR = new Color(76, 175, 80);
    private static final Color OCCUPIED_COLOR = new Color(244, 67, 54);
    private static final Color RESERVED_COLOR = new Color(255, 193, 7);
    private static final Color CHARGING_COLOR = new Color(33, 150, 243);
    private static final Color DISABLED_COLOR = new Color(156, 39, 176);
    private static final Color HOVER_COLOR = new Color(255, 255, 255, 100);
    
    public CleanParkingGrid(ParkingSlotDAO dao, int floor) {
        this.dao = dao;
        this.floor = floor;
        
        setBackground(BACKGROUND_COLOR);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(GRID_PADDING, GRID_PADDING, GRID_PADDING, GRID_PADDING));
        
        reload();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        AppEvents.addListener(listener);
    }

    @Override
    public void removeNotify() {
        AppEvents.removeListener(listener);
        super.removeNotify();
    }
    
    public void reload() {
        removeAll();
        
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        slots.removeIf(SlotData::isRental);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(SLOT_SPACING/2, SLOT_SPACING/2, SLOT_SPACING/2, SLOT_SPACING/2);
        
        int slotIndex = 0;
        for (int row = 0; row < (slots.size() + COLUMNS - 1) / COLUMNS; row++) {
            for (int col = 0; col < COLUMNS && slotIndex < slots.size(); col++) {
                SlotData slot = slots.get(slotIndex++);
                
                gbc.gridx = col;
                gbc.gridy = row;
                
                InteractiveSlotButton slotButton = new InteractiveSlotButton(slot, dao);
                add(slotButton, gbc);
            }
        }
        
        revalidate();
        repaint();
    }
}

/**
 * Interactive Slot Button - Clean, Touch-Friendly Design
 * Features: Big buttons, clear visual feedback, context menus
 */
class InteractiveSlotButton extends JButton {
    private final SlotData slot;
    private final ParkingSlotDAO dao;
    private Color currentColor;
    private boolean isHovered = false;
    
    // Color constants
    private static final Color FREE_COLOR = new Color(76, 175, 80);
    private static final Color OCCUPIED_COLOR = new Color(244, 67, 54);
    private static final Color RESERVED_COLOR = new Color(255, 193, 7);
    private static final Color CHARGING_COLOR = new Color(33, 150, 243);
    private static final Color DISABLED_COLOR = new Color(156, 39, 176);
    
    public InteractiveSlotButton(SlotData slot, ParkingSlotDAO dao) {
        this.slot = slot;
        this.dao = dao;
        
        setupButton();
        updateAppearance();
        setupInteractions();
    }
    
    private void setupButton() {
        setPreferredSize(new Dimension(100, 100));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        
        // Set font for slot number
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setText(slot.getSlotName());
        setForeground(Color.WHITE);
        
        // Add tooltip with detailed information
        setToolTipText(createTooltip());
    }
    
    private void updateAppearance() {
        currentColor = getSlotColor();
        repaint();
    }
    
    private Color getSlotColor() {
        if (slot.isReserved()) {
            return RESERVED_COLOR;
        } else if (slot.isOccupied()) {
            return OCCUPIED_COLOR;
        } else if (slot.isCharging()) {
            return CHARGING_COLOR;
        } else if (slot.getSlotType() != null && slot.getSlotType().equals("DISABLED")) {
            return DISABLED_COLOR;
        } else {
            return FREE_COLOR;
        }
    }
    
    private void setupInteractions() {
        // Mouse hover effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                repaint();
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    showContextMenu(e);
                }
            }
        });
        
        // Keyboard support
        setMnemonic(slot.getSlotName().charAt(slot.getSlotName().length() - 1));
        addActionListener(e -> showSlotActions());
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 12, 12);
        
        // Draw main button background
        Color bgColor = isHovered ? currentColor.brighter() : currentColor;
        g2d.setColor(bgColor);
        g2d.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 12, 12);
        
        // Draw border
        g2d.setColor(bgColor.darker());
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 12, 12);
        
        // Draw status indicator
        drawStatusIndicator(g2d);
        
        // Draw slot number
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        String text = slot.getSlotName();
        int textX = (getWidth() - fm.stringWidth(text)) / 2;
        int textY = (getHeight() + fm.getAscent()) / 2 - 5;
        g2d.drawString(text, textX, textY);
        
        g2d.dispose();
        
        // Draw text using super method for proper alignment
        super.paintComponent(g);
    }
    
    private void drawStatusIndicator(Graphics2D g2d) {
        // Draw small status icon in top-right corner
        int iconSize = 20;
        int x = getWidth() - iconSize - 5;
        int y = 5;
        
        if (slot.isOccupied()) {
            // Car icon
            g2d.setColor(Color.WHITE);
            g2d.fillRect(x + 2, y + 8, 12, 6);
            g2d.fillOval(x, y + 6, 4, 4);
            g2d.fillOval(x + 12, y + 6, 4, 4);
        } else if (slot.isCharging()) {
            // Charging icon
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString("⚡", x + 2, y + 14);
        } else if (slot.getSlotType() != null && slot.getSlotType().equals("DISABLED")) {
            // Disabled icon
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString("♿", x + 2, y + 14);
        }
    }
    
    private String createTooltip() {
        StringBuilder sb = new StringBuilder("<html>");
        sb.append("<b>").append(slot.getSlotName()).append("</b><br>");
        sb.append("Status: ").append(slot.getStatus()).append("<br>");
        
        if (slot.isOccupied()) {
            sb.append("Vehicle: ").append(slot.getVehicleNumber()).append("<br>");
            sb.append("Ticket: ").append(slot.getTicketId()).append("<br>");
        }
        
        if (slot.isReserved()) {
            sb.append("Reserved by: ").append(slot.getReserver()).append("<br>");
        }
        
        if (slot.isCharging()) {
            sb.append("Charging Station<br>");
        }
        
        sb.append("Payment: ").append(slot.getPaymentStatus()).append("<br>");
        sb.append("<i>Click for actions</i>");
        sb.append("</html>");
        
        return sb.toString();
    }
    
    private void showSlotActions() {
        String[] actions = getAvailableActions();
        
        if (actions.length == 0) {
            JOptionPane.showMessageDialog(this, "No actions available for this slot.");
            return;
        }
        
        String choice = (String) JOptionPane.showInputDialog(
            this,
            "Choose action for " + slot.getSlotName(),
            "Slot Actions",
            JOptionPane.QUESTION_MESSAGE,
            null,
            actions,
            actions[0]
        );
        
        if (choice != null) {
            executeAction(choice);
        }
    }
    
    private void showContextMenu(MouseEvent e) {
        JPopupMenu contextMenu = new JPopupMenu();
        
        // Add action items
        String[] actions = getAvailableActions();
        for (String action : actions) {
            JMenuItem item = new JMenuItem(action);
            item.addActionListener(evt -> executeAction(action));
            contextMenu.add(item);
        }
        
        // Add separator
        if (actions.length > 0) {
            contextMenu.addSeparator();
        }
        
        // Add info item
        JMenuItem infoItem = new JMenuItem("View Details");
        infoItem.addActionListener(evt -> showSlotDetails());
        contextMenu.add(infoItem);
        
        contextMenu.show(this, e.getX(), e.getY());
    }
    
    private String[] getAvailableActions() {
        if (slot.isCharging()) {
            return new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        } else {
            return new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        }
    }
    
    private void executeAction(String action) {
        switch (action) {
            case "Vehicle Entry":
                handleVehicleEntry();
                break;
            case "Vehicle Exit":
                handleVehicleExit();
                break;
            case "Reserve":
                handleReserve();
                break;
            case "Release Reservation":
                handleReleaseReservation();
                break;
            case "Payment Status":
                showPaymentStatus();
                break;
        }
    }
    
    private void handleVehicleEntry() {
        if (slot.isOccupied()) {
            showMessage("Slot already occupied.", "Error");
            return;
        }
        
        String vehicle = JOptionPane.showInputDialog(this, "Enter Vehicle Number:", "Vehicle Entry", JOptionPane.QUESTION_MESSAGE);
        if (vehicle == null || vehicle.trim().isEmpty()) return;
        
        String ticket = java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        dao.assignVehicle(slot.getSlotId(), vehicle.trim(), ticket);
        
        // Show payment dialog
        double amount = slot.isCharging() ? 8.0 : 5.0;
        String paymentChoice = PaymentDialog.showPaymentDialog(this, slot.getSlotName(), amount);
        if (!"CANCELLED".equals(paymentChoice)) {
            dao.updatePaymentStatus(slot.getSlotId(), paymentChoice);
        }
        
        showMessage("Vehicle entered.\nTicket ID: " + ticket, "Success");
        refreshSlot();
    }
    
    private void handleVehicleExit() {
        if (!slot.isOccupied()) {
            showMessage("Slot not occupied.", "Error");
            return;
        }
        
        String ticket = JOptionPane.showInputDialog(this, "Enter Ticket ID:", "Vehicle Exit", JOptionPane.QUESTION_MESSAGE);
        if (ticket == null || ticket.trim().isEmpty()) return;
        
        // Check if payment is pending
        if (slot.isPaymentPending()) {
            double amount = slot.isCharging() ? 8.0 : 5.0;
            String paymentChoice = PaymentDialog.showPaymentDialog(this, slot.getSlotName(), amount);
            if ("CANCELLED".equals(paymentChoice)) return;
            dao.updatePaymentStatus(slot.getSlotId(), paymentChoice);
        }
        
        boolean success = dao.releaseVehicle(slot.getSlotId(), ticket.trim());
        showMessage(success ? "Vehicle exited." : "Invalid Ticket ID.", success ? "Success" : "Error");
        refreshSlot();
    }
    
    private void handleReserve() {
        if (slot.isOccupied()) {
            showMessage("Slot is occupied. Cannot reserve.", "Error");
            return;
        }
        
        String name = JOptionPane.showInputDialog(this, "Reserve for (name):", "Reserve Slot", JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        
        dao.reserveSlot(slot.getSlotId(), name.trim());
        showMessage("Reserved for " + name.trim(), "Success");
        refreshSlot();
    }
    
    private void handleReleaseReservation() {
        if (!slot.isReserved()) {
            showMessage("Slot is not reserved.", "Error");
            return;
        }
        
        dao.releaseReservation(slot.getSlotId());
        showMessage("Reservation released.", "Success");
        refreshSlot();
    }
    
    private void showPaymentStatus() {
        String status = "Payment Status: " + slot.getPaymentStatus() + "\n" +
                       "Slot: " + slot.getSlotName() + "\n" +
                       "Vehicle: " + (slot.getVehicleNumber() != null ? slot.getVehicleNumber() : "None");
        JOptionPane.showMessageDialog(this, status, "Payment Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showSlotDetails() {
        String details = "<html><b>Slot Details</b><br>" +
                        "Name: " + slot.getSlotName() + "<br>" +
                        "Status: " + slot.getStatus() + "<br>" +
                        "Type: " + (slot.getSlotType() != null ? slot.getSlotType() : "Standard") + "<br>" +
                        "Floor: " + slot.getFloor() + "<br>" +
                        "Payment: " + slot.getPaymentStatus() + "<br>" +
                        (slot.isOccupied() ? "Vehicle: " + slot.getVehicleNumber() + "<br>Ticket: " + slot.getTicketId() + "<br>" : "") +
                        (slot.isReserved() ? "Reserved by: " + slot.getReserver() + "<br>" : "") +
                        "</html>";
        
        JOptionPane.showMessageDialog(this, details, "Slot Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void refreshSlot() {
        SlotData fresh = dao.getSlot(slot.getSlotId());
        if (fresh != null) {
            // Update slot data
            slot.setStatus(fresh.getStatus());
            slot.setVehicleNumber(fresh.getVehicleNumber());
            slot.setTicketId(fresh.getTicketId());
            slot.setReserver(fresh.getReserver());
            slot.setPaymentStatus(fresh.getPaymentStatus());
            
            updateAppearance();
            setToolTipText(createTooltip());
            AppEvents.fireDataChanged();
        }
    }
}

/**
 * Clean Floor Selector - Modern Touch-Friendly Buttons
 */
class CleanFloorSelector extends JPanel {
    private final int currentFloor;
    private final FloorChangeListener listener;
    
    public interface FloorChangeListener {
        void onFloorChanged(int floor);
    }
    
    public CleanFloorSelector(int currentFloor, FloorChangeListener listener) {
        this.currentFloor = currentFloor;
        this.listener = listener;
        
        setBackground(new Color(248, 250, 252));
        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        createFloorButtons();
    }
    
    private void createFloorButtons() {
        for (int i = 1; i <= 4; i++) {
            JButton floorBtn = createFloorButton(i);
            add(floorBtn);
        }
    }
    
    private JButton createFloorButton(int floorNumber) {
        JButton button = new JButton("Floor " + floorNumber);
        
        // Modern button styling
        button.setPreferredSize(new Dimension(120, 50));
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        
        // Set colors based on selection
        if (floorNumber == currentFloor) {
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(33, 150, 243));
        } else {
            button.setForeground(new Color(51, 65, 85));
            button.setBackground(new Color(226, 232, 240));
        }
        
        // Add hover effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (floorNumber != currentFloor) {
                    button.setBackground(new Color(200, 200, 200));
                }
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (floorNumber != currentFloor) {
                    button.setBackground(new Color(226, 232, 240));
                }
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        
        // Add click action
        button.addActionListener(e -> {
            if (floorNumber != currentFloor) {
                listener.onFloorChanged(floorNumber);
            }
        });
        
        return button;
    }
}
