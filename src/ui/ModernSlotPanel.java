import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.util.UUID;

/**
 * Modern Slot Panel with realistic parking slot appearance
 * Features: Gradient backgrounds, shadows, rounded corners, status animations
 */
public class ModernSlotPanel extends JPanel {
    private SlotData slot;
    private final ParkingSlotDAO dao;
    private final JLabel nameLabel;
    private final JLabel iconLabel;
    
    // Animation properties
    private Timer animationTimer;
    private Color currentColor;
    private Color targetColor;
    private long animationStartTime;
    private static final int ANIMATION_DURATION = 300;
    
    // Visual properties
    private static final int CORNER_RADIUS = 8;
    private static final int SHADOW_OFFSET = 3;
    
    // Status colors
    private static final Color FREE_COLOR = new Color(76, 175, 80);
    private static final Color OCCUPIED_COLOR = new Color(244, 67, 54);
    private static final Color RESERVED_COLOR = new Color(255, 193, 7);
    private static final Color CHARGING_COLOR = new Color(33, 150, 243);
    private static final Color DISABLED_COLOR = new Color(156, 39, 176);
    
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

    public ModernSlotPanel(SlotData slot, ParkingSlotDAO dao) {
        this.slot = slot;
        this.dao = dao;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(90, 90));
        setOpaque(false);
        
        // Initialize current color
        currentColor = getStatusColor();
        targetColor = currentColor;

        nameLabel = new JLabel(slot.getSlotName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        nameLabel.setForeground(Color.WHITE);
        add(nameLabel, BorderLayout.SOUTH);

        iconLabel = new JLabel("", SwingConstants.CENTER);
        add(iconLabel, BorderLayout.CENTER);

        updateVisuals();
        setToolTipText(buildTooltip());

        addMouseListener(new MouseAdapter() {
            @Override 
            public void mouseClicked(MouseEvent e) { 
                onClick(); 
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw shadow
        drawShadow(g2d);
        
        // Draw main slot background
        drawSlotBackground(g2d);
        
        // Draw slot border
        drawSlotBorder(g2d);
        
        // Draw status indicator
        drawStatusIndicator(g2d);
        
        g2d.dispose();
    }
    
    private void drawShadow(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillRoundRect(SHADOW_OFFSET, SHADOW_OFFSET, 
                         getWidth() - SHADOW_OFFSET, getHeight() - SHADOW_OFFSET, 
                         CORNER_RADIUS, CORNER_RADIUS);
    }
    
    private void drawSlotBackground(Graphics2D g2d) {
        // Create gradient background
        GradientPaint gradient = new GradientPaint(
            0, 0, currentColor,
            0, getHeight(), currentColor.darker()
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(0, 0, getWidth() - SHADOW_OFFSET, getHeight() - SHADOW_OFFSET, 
                         CORNER_RADIUS, CORNER_RADIUS);
    }
    
    private void drawSlotBorder(Graphics2D g2d) {
        g2d.setColor(currentColor.brighter());
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(1, 1, getWidth() - SHADOW_OFFSET - 2, getHeight() - SHADOW_OFFSET - 2, 
                         CORNER_RADIUS, CORNER_RADIUS);
    }
    
    private void drawStatusIndicator(Graphics2D g2d) {
        if (slot.isCharging()) {
            // Draw charging indicator
            g2d.setColor(Color.CYAN);
            g2d.fillOval(getWidth() - 20, 5, 12, 12);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 8));
            g2d.drawString("⚡", getWidth() - 18, 13);
        } else if (slot.getSlotType() != null && slot.getSlotType().equals("DISABLED")) {
            // Draw disabled indicator
            g2d.setColor(Color.MAGENTA);
            g2d.fillRect(getWidth() - 20, 5, 12, 12);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 8));
            g2d.drawString("♿", getWidth() - 18, 13);
        }
    }

    private String buildTooltip() {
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
        
        sb.append("Payment: ").append(slot.getPaymentStatus());
        sb.append("</html>");
        
        return sb.toString();
    }

    private void updateVisuals() {
        Color newColor = getStatusColor();
        if (!newColor.equals(targetColor)) {
            animateColorTransition(newColor);
        }
        
        if (slot.isReserved()) {
            iconLabel.setIcon(null);
        } else if (slot.isOccupied()) {
            iconLabel.setIcon(carIcon);
        } else if (slot.isCharging()) {
            iconLabel.setIcon(electricIcon);
        } else {
            iconLabel.setIcon(null);
        }
        
        nameLabel.setText(slot.getSlotName());
        setToolTipText(buildTooltip());
    }
    
    private Color getStatusColor() {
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
    
    private void animateColorTransition(Color newColor) {
        targetColor = newColor;
        animationStartTime = System.currentTimeMillis();
        
        if (animationTimer != null) {
            animationTimer.stop();
        }
        
        animationTimer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - animationStartTime;
            float progress = Math.min(1.0f, elapsed / (float) ANIMATION_DURATION);
            
            // Interpolate between current and target color
            currentColor = interpolateColor(currentColor, targetColor, progress);
            repaint();
            
            if (progress >= 1.0f) {
                animationTimer.stop();
                currentColor = targetColor;
            }
        });
        
        animationTimer.start();
    }
    
    private Color interpolateColor(Color from, Color to, float progress) {
        int r = (int) (from.getRed() + (to.getRed() - from.getRed()) * progress);
        int g = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * progress);
        int b = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * progress);
        int a = (int) (from.getAlpha() + (to.getAlpha() - from.getAlpha()) * progress);
        
        return new Color(r, g, b, a);
    }

    private void onClick() {
        String[] ops;
        if (slot.isCharging()) {
            ops = new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        } else {
            ops = new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        }
        
        String choice = (String) JOptionPane.showInputDialog(
                this, "Choose action for " + slot.getSlotName(), "Slot Actions",
                JOptionPane.PLAIN_MESSAGE, null, ops, ops[0]);
        if (choice == null) return;

        switch (choice) {
            case "Vehicle Entry": {
                if (slot.isOccupied()) { 
                    JOptionPane.showMessageDialog(this, "Slot already occupied."); 
                    return; 
                }
                String vehicle = JOptionPane.showInputDialog(this, "Enter Vehicle Number:");
                if (vehicle == null || vehicle.trim().isEmpty()) return;
                String ticket = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                dao.assignVehicle(slot.getSlotId(), vehicle.trim(), ticket);
                
                // Show payment dialog
                double amount = slot.isCharging() ? 8.0 : 5.0;
                String paymentChoice = PaymentDialog.showPaymentDialog(this, slot.getSlotName(), amount);
                if (!"CANCELLED".equals(paymentChoice)) {
                    dao.updatePaymentStatus(slot.getSlotId(), paymentChoice);
                }
                
                JOptionPane.showMessageDialog(this, "Vehicle entered.\nTicket ID: " + ticket);
                break;
            }
            case "Vehicle Exit": {
                if (!slot.isOccupied()) { 
                    JOptionPane.showMessageDialog(this, "Slot not occupied."); 
                    return; 
                }
                String ticket = JOptionPane.showInputDialog(this, "Enter Ticket ID:");
                if (ticket == null || ticket.trim().isEmpty()) return;
                
                // Check if payment is pending
                if (slot.isPaymentPending()) {
                    double amount = slot.isCharging() ? 8.0 : 5.0;
                    String paymentChoice = PaymentDialog.showPaymentDialog(this, slot.getSlotName(), amount);
                    if ("CANCELLED".equals(paymentChoice)) return;
                    dao.updatePaymentStatus(slot.getSlotId(), paymentChoice);
                }
                
                boolean ok = dao.releaseVehicle(slot.getSlotId(), ticket.trim());
                JOptionPane.showMessageDialog(this, ok ? "Vehicle exited." : "Invalid Ticket ID.");
                break;
            }
            case "Reserve": {
                if (slot.isOccupied()) { 
                    JOptionPane.showMessageDialog(this, "Slot is occupied. Cannot reserve."); 
                    return; 
                }
                String name = JOptionPane.showInputDialog(this, "Reserve for (name):");
                if (name == null || name.trim().isEmpty()) return;
                dao.reserveSlot(slot.getSlotId(), name.trim());
                JOptionPane.showMessageDialog(this, "Reserved for " + name.trim());
                break;
            }
            case "Release Reservation": {
                if (!slot.isReserved()) { 
                    JOptionPane.showMessageDialog(this, "Slot is not reserved."); 
                    return; 
                }
                dao.releaseReservation(slot.getSlotId());
                JOptionPane.showMessageDialog(this, "Reservation released.");
                break;
            }
            case "Payment Status": {
                String status = "Payment Status: " + slot.getPaymentStatus() + "\n" +
                               "Slot: " + slot.getSlotName() + "\n" +
                               "Vehicle: " + (slot.getVehicleNumber() != null ? slot.getVehicleNumber() : "None");
                JOptionPane.showMessageDialog(this, status, "Payment Information", JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
        
        // Update slot data and visuals
        SlotData fresh = dao.getSlot(slot.getSlotId());
        if (fresh != null) slot = fresh;
        updateVisuals();
        AppEvents.fireDataChanged();
    }
}