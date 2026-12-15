import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.UUID;

/**
 * Refined Parking Grid Panel
 * Features: Clear names, floor numbers, responsive layout, interactive slots with booking menus
 */
public class ParkingGridPanel extends JPanel {
    private final ParkingSlotDAO dao;
    private final int floor;

    private final Runnable listener = this::reload;
    
    // Enhanced spacing for better clarity
    private static final int HORIZONTAL_GAP = 12;
    private static final int VERTICAL_GAP = 12;
    private static final int PADDING = 20;

    public ParkingGridPanel(ParkingSlotDAO dao, int floor) {
        this.dao = dao;
        this.floor = floor;
        
        // Enhanced layout with better spacing
        setLayout(new GridLayout(6, 7, HORIZONTAL_GAP, VERTICAL_GAP));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        setBackground(new Color(245, 245, 250));
        
        reload();
        AppEvents.addListener(listener);
    }

    public void reload() {
        removeAll();
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        
        // Separate rental system: do not render rental slots in the main grid
        slots.removeIf(SlotData::isRental);
        
        // Add refined slot panels with clear names
        for (SlotData s : slots) {
            add(new RefinedSlotPanel(s, dao, floor));
        }
        
        revalidate();
        repaint();
    }
}

/**
 * Refined Slot Panel with Enhanced Design
 * Features: Clear names, floor numbers, better visibility, booking menus
 */
class RefinedSlotPanel extends JPanel {
    private SlotData slot;
    private final ParkingSlotDAO dao;
    private final int floor;
    private final JLabel nameLabel;
    private final JLabel floorLabel;
    private final JLabel iconLabel;
    private boolean isHovered = false;

    private static ImageIcon carIcon;
    private static ImageIcon electricIcon;
    
    static {
        try {
            ImageIcon raw = new ImageIcon("resources/images/car.png");
            if (raw.getIconWidth() <= 0) raw = new ImageIcon("car.png");
            if (raw.getIconWidth() <= 0) raw = new ImageIcon("lib/car.png");
            if (raw.getIconWidth() > 0) {
                Image img = raw.getImage().getScaledInstance(40, 25, Image.SCALE_SMOOTH);
                carIcon = new ImageIcon(img);
            }
        } catch (Exception e) { carIcon = null; }
        
        try {
            ImageIcon raw = new ImageIcon("resources/images/electric.jpg");
            if (raw.getIconWidth() <= 0) raw = new ImageIcon("electric.jpg");
            if (raw.getIconWidth() > 0) {
                Image img = raw.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
                electricIcon = new ImageIcon(img);
            }
        } catch (Exception e) { electricIcon = null; }
    }

    public RefinedSlotPanel(SlotData slot, ParkingSlotDAO dao, int floor) {
        this.slot = slot;
        this.dao = dao;
        this.floor = floor;
        
        setLayout(new BorderLayout(5, 5));
        setPreferredSize(new Dimension(100, 100)); // Bigger for touch-friendly interaction
        setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 2));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Floor label at top
        floorLabel = new JLabel("F" + floor, SwingConstants.CENTER);
        floorLabel.setFont(new Font("Segoe UI", Font.BOLD, 9));
        floorLabel.setForeground(new Color(100, 100, 100));
        add(floorLabel, BorderLayout.NORTH);
        
        // Icon label in center (car or charging icon)
        iconLabel = new JLabel("", SwingConstants.CENTER);
        add(iconLabel, BorderLayout.CENTER);

        // Name label at bottom - CLEAR AND PROMINENT
        nameLabel = new JLabel(slot.getSlotName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(Color.WHITE);
        add(nameLabel, BorderLayout.SOUTH);

        applyColor();

        setToolTipText(buildTooltip());
        
        // Enhanced mouse interactions
        addMouseListener(new MouseAdapter() {
            @Override 
            public void mouseClicked(MouseEvent e) { 
                onClick(); 
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 2));
                repaint();
            }
        });
    }

    private String buildTooltip() {
        StringBuilder sb = new StringBuilder("<html><b>" + slot.getSlotName() + " - Floor " + floor + "</b><br>");
        sb.append("Status: ").append(slot.getStatus()).append("<br>");
        
        if (slot.isOccupied()) {
            sb.append("Vehicle: ").append(slot.getVehicleNumber()).append("<br>");
            sb.append("Ticket: ").append(slot.getTicketId()).append("<br>");
        }
        
        if (slot.isReserved()) {
            sb.append("Reserved by: ").append(slot.getReserver()).append("<br>");
        }
        
        if (slot.isCharging()) {
            sb.append("⚡ Charging Station<br>");
        }
        
        sb.append("<i>Click to manage this slot</i></html>");
        return sb.toString();
    }

    private void applyColor() {
        if (slot.isReserved()) {
            setBackground(Color.YELLOW);
            iconLabel.setIcon(null);
            floorLabel.setForeground(Color.BLACK);
        } else if (slot.isOccupied()) {
            setBackground(new Color(255, 240, 240)); // Light red tint
            iconLabel.setIcon(carIcon);
            floorLabel.setForeground(Color.BLACK);
        } else if (slot.isCharging()) {
            setBackground(new Color(200, 230, 255)); // Light blue
            iconLabel.setIcon(electricIcon);
            floorLabel.setForeground(Color.BLACK);
        } else {
            setBackground(new Color(220, 255, 220)); // Light green
            iconLabel.setIcon(null);
            floorLabel.setForeground(new Color(100, 150, 100));
        }
        
        nameLabel.setText(slot.getSlotName());
        setToolTipText(buildTooltip());
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Add subtle hover glow effect
        if (isHovered) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(100, 150, 255, 30));
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);
            g2d.dispose();
        }
    }

    private void onClick() {
        String[] ops;
        if (slot.isCharging()) {
            ops = new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        } else {
            ops = new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        }
        
        String choice = (String) JOptionPane.showInputDialog(
                this, 
                "Choose action for " + slot.getSlotName() + " (Floor " + floor + ")",
                "Slot Management - Floor " + floor,
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                ops, 
                ops[0]);
        if (choice == null) return;

        switch (choice) {
            case "Vehicle Entry": {
                if (slot.isOccupied()) { 
                    JOptionPane.showMessageDialog(this, "Slot already occupied.", "Already Occupied", JOptionPane.WARNING_MESSAGE); 
                    return; 
                }
                String vehicle = JOptionPane.showInputDialog(this, "Enter Vehicle Number:", "Vehicle Entry", JOptionPane.QUESTION_MESSAGE);
                if (vehicle == null || vehicle.trim().isEmpty()) return;
                String ticket = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                dao.assignVehicle(slot.getSlotId(), vehicle.trim(), ticket);
                
                // Show payment dialog
                double amount = slot.isCharging() ? 8.0 : 5.0;
                String paymentChoice = PaymentDialog.showPaymentDialog(this, slot.getSlotName(), amount);
                if (!"CANCELLED".equals(paymentChoice)) {
                    dao.updatePaymentStatus(slot.getSlotId(), paymentChoice);
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Vehicle entered successfully!\nTicket ID: " + ticket + "\nSlot: " + slot.getSlotName(), 
                    "Entry Confirmed", 
                    JOptionPane.INFORMATION_MESSAGE);
                break;
            }
            case "Vehicle Exit": {
                if (!slot.isOccupied()) { 
                    JOptionPane.showMessageDialog(this, "Slot not occupied.", "Not Occupied", JOptionPane.INFORMATION_MESSAGE); 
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
                
                boolean ok = dao.releaseVehicle(slot.getSlotId(), ticket.trim());
                JOptionPane.showMessageDialog(this, 
                    ok ? "Vehicle exited successfully!" : "Invalid Ticket ID.", 
                    ok ? "Exit Confirmed" : "Error", 
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                break;
            }
            case "Reserve": {
                if (slot.isOccupied()) { 
                    JOptionPane.showMessageDialog(this, "Slot is occupied. Cannot reserve.", "Cannot Reserve", JOptionPane.WARNING_MESSAGE); 
                    return; 
                }
                String name = JOptionPane.showInputDialog(this, "Reserve for (name):", "Reserve Slot", JOptionPane.QUESTION_MESSAGE);
                if (name == null || name.trim().isEmpty()) return;
                dao.reserveSlot(slot.getSlotId(), name.trim());
                JOptionPane.showMessageDialog(this, "Reserved for " + name.trim(), "Reservation Confirmed", JOptionPane.INFORMATION_MESSAGE);
                break;
            }
            case "Release Reservation": {
                if (!slot.isReserved()) { 
                    JOptionPane.showMessageDialog(this, "Slot is not reserved.", "Not Reserved", JOptionPane.INFORMATION_MESSAGE); 
                    return; 
                }
                dao.releaseReservation(slot.getSlotId());
                JOptionPane.showMessageDialog(this, "Reservation released.", "Reservation Released", JOptionPane.INFORMATION_MESSAGE);
                break;
            }
            case "Payment Status": {
                String status = "Payment Status: " + slot.getPaymentStatus() + "\n" +
                               "Slot: " + slot.getSlotName() + " (Floor " + floor + ")\n" +
                               "Vehicle: " + (slot.getVehicleNumber() != null ? slot.getVehicleNumber() : "None");
                JOptionPane.showMessageDialog(this, status, "Payment Information", JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
        
        // Pull fresh row + repaint
        SlotData fresh = dao.getSlot(slot.getSlotId());
        if (fresh != null) {
            slot.setStatus(fresh.getStatus());
            slot.setVehicleNumber(fresh.getVehicleNumber());
            slot.setTicketId(fresh.getTicketId());
            slot.setReserver(fresh.getReserver());
            slot.setPaymentStatus(fresh.getPaymentStatus());
        }
        applyColor();
        AppEvents.fireDataChanged();
    }
}