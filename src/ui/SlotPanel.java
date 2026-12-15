import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.UUID;

public class SlotPanel extends JPanel {
    private SlotData slot;
    private final ParkingSlotDAO dao;
    private final JLabel nameLabel;
    private final JLabel iconLabel;

    private static ImageIcon carIcon;
    private static ImageIcon electricIcon;
    static {
        try {
            ImageIcon raw = new ImageIcon("resources/images/car.png");
            if (raw.getIconWidth() <= 0) raw = new ImageIcon("car.png");
            if (raw.getIconWidth() <= 0) raw = new ImageIcon("lib/car.png");
            if (raw.getIconWidth() > 0) {
                // Scale icon to better fit the slot panel (larger for visibility)
                // Panel preferred size is 90x90 so use a wider image while keeping aspect ratio
                Image img = raw.getImage().getScaledInstance(80, 50, Image.SCALE_SMOOTH);
                carIcon = new ImageIcon(img);
            }
        } catch (Exception e) { carIcon = null; }
        
        try {
            ImageIcon raw = new ImageIcon("resources/images/electric.jpg");
            if (raw.getIconWidth() <= 0) raw = new ImageIcon("electric.jpg");
            if (raw.getIconWidth() > 0) {
                Image img = raw.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                electricIcon = new ImageIcon(img);
            }
        } catch (Exception e) { electricIcon = null; }
    }

    public SlotPanel(SlotData slot, ParkingSlotDAO dao) {
        this.slot = slot;
        this.dao = dao;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(90, 90));
        setBorder(BorderFactory.createLineBorder(Color.BLACK));

        nameLabel = new JLabel(slot.getSlotName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 11));
        add(nameLabel, BorderLayout.SOUTH);

        iconLabel = new JLabel("", SwingConstants.CENTER);
        add(iconLabel, BorderLayout.CENTER);

        applyColor();

        setToolTipText(buildTooltip());

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onClick(); }
        });
    }

    private String buildTooltip() {
        StringBuilder sb = new StringBuilder(slot.getSlotName() + " - " + slot.getStatus());
        if (slot.isOccupied()) sb.append(" | Vehicle: ").append(slot.getVehicleNumber())
                                 .append(" | Ticket: ").append(slot.getTicketId());
        if (slot.isReserved()) sb.append(" | Reserved by: ").append(slot.getReserver());
        return sb.toString();
    }

    private void applyColor() {
        if (slot.isReserved()) {
            setBackground(Color.YELLOW);
            iconLabel.setIcon(null);
        } else if (slot.isOccupied()) {
            setBackground(Color.WHITE);
            iconLabel.setIcon(carIcon);
        } else if (slot.isCharging()) {
            setBackground(new Color(144, 238, 144)); // Light green for charging points
            iconLabel.setIcon(electricIcon);
        } else {
            setBackground(Color.GREEN);
            iconLabel.setIcon(null);
        }
        nameLabel.setText(slot.getSlotName());
        setToolTipText(buildTooltip());
        repaint();
    }

    private void onClick() {
        String[] ops;
        if (slot.isCharging()) {
            ops = new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        } else {
            // Remove rental management from grid actions; rental is handled in separate portal
            ops = new String[]{"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "Payment Status"};
        }
        
        String choice = (String) JOptionPane.showInputDialog(
                this, "Choose action for " + slot.getSlotName(), "Slot Actions",
                JOptionPane.PLAIN_MESSAGE, null, ops, ops[0]);
        if (choice == null) return;

        switch (choice) {
            case "Vehicle Entry": {
                if (slot.isOccupied()) { JOptionPane.showMessageDialog(this, "Slot already occupied."); return; }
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
                if (!slot.isOccupied()) { JOptionPane.showMessageDialog(this, "Slot not occupied."); return; }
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
                if (slot.isOccupied()) { JOptionPane.showMessageDialog(this, "Slot is occupied. Cannot reserve."); return; }
                String name = JOptionPane.showInputDialog(this, "Reserve for (name):");
                if (name == null || name.trim().isEmpty()) return;
                dao.reserveSlot(slot.getSlotId(), name.trim());
                JOptionPane.showMessageDialog(this, "Reserved for " + name.trim());
                break;
            }
            case "Release Reservation": {
                if (!slot.isReserved()) { JOptionPane.showMessageDialog(this, "Slot is not reserved."); return; }
                dao.releaseReservation(slot.getSlotId());
                JOptionPane.showMessageDialog(this, "Reservation released.");
                break;
            }
            // Rental actions removed from grid
            case "Payment Status": {
                String status = "Payment Status: " + slot.getPaymentStatus() + "\n" +
                               "Slot: " + slot.getSlotName() + "\n" +
                               "Vehicle: " + (slot.getVehicleNumber() != null ? slot.getVehicleNumber() : "None");
                JOptionPane.showMessageDialog(this, status, "Payment Information", JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
        // Pull fresh row + repaint
        SlotData fresh = dao.getSlot(slot.getSlotId());
        if (fresh != null) slot = fresh;
        applyColor();
        AppEvents.fireDataChanged();
    }
}
