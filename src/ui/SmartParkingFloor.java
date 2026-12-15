import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;
import java.util.*;

// Enum definitions for SmartParkingFloor (must be before classes that use them)
enum SmartRoadType { MAIN, CONNECTOR, CROSSWALK }
enum SmartDirection { HORIZONTAL, VERTICAL }

/**
 * Realistic Smart Parking Floor
 * Features: Entry/Exit points, road paths, responsive layout, interactive slots
 */
public class SmartParkingFloor extends JPanel {
    private final ParkingSlotDAO dao;
    private final int floor;
    private final Runnable listener = this::reload;
    
    // Layout components
    private final List<ParkingSlotComponent> parkingSlots = new ArrayList<>();
    private EntryExitComponent entryPoint, exitPoint;
    private final List<RoadComponent> roads = new ArrayList<>();

    // Responsive layout properties (6 rows x 7 columns = 42 slots)
    private int cellWidth = 96;
    private int cellHeight = 62;
    private static final int GRID_COLS = 7;
    private static final int HORIZONTAL_GAP = 14;
    private static final int ROW_GAP = 12;
    private static final int ROAD_HEIGHT = 42;
    private static final int ROAD_WIDTH = 34;

    public SmartParkingFloor(ParkingSlotDAO dao, int floor) {
        this.dao = dao;
        this.floor = floor;

        setBackground(new Color(245, 245, 250));
        setLayout(null);
        setPreferredSize(new Dimension(1040, 680));

        initializeLayout();
        reload();
        ToolTipManager.sharedInstance().registerComponent(this);

        // Make panel responsive
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizeComponents();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { handleMouseClick(e); }
            @Override
            public void mouseEntered(MouseEvent e) { handleMouseMove(e); }
            @Override
            public void mouseExited(MouseEvent e) { clearHoverStates(); }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) { handleMouseMove(e); }
        });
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
    
    private void initializeLayout() {
        entryPoint = new EntryExitComponent("Entry", true);
        exitPoint = new EntryExitComponent("Exit", false);
        updateRoadLayout();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw background
        drawBackground(g2d);
        
        // Draw roads (behind everything)
        for (RoadComponent road : roads) {
            if (road.isVisible()) {
                road.draw(g2d);
            }
        }
        
        // Draw entry/exit points
        if (entryPoint.isVisible()) entryPoint.draw(g2d);
        if (exitPoint.isVisible()) exitPoint.draw(g2d);
        
        // Draw parking slots
        for (ParkingSlotComponent slot : parkingSlots) {
            if (slot.isVisible()) {
                slot.draw(g2d);
            }
        }
        
        // Draw floor info
        drawFloorInfo(g2d);
        
        g2d.dispose();
    }
    
    private void drawBackground(Graphics2D g2d) {
        // Light gradient background
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(250, 250, 255),
            0, getHeight(), new Color(245, 245, 250)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
    
    private void drawFloorInfo(Graphics2D g2d) {
        g2d.setColor(new Color(51, 65, 85));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2d.drawString("Floor " + floor, 15, 25);
    }
    
    private void resizeComponents() {
        updateRoadLayout();
        repositionSlots();
        repaint();
    }

    private int effectiveWidth() {
        return Math.max(getWidth(), 1040);
    }

    private int effectiveHeight() {
        return Math.max(getHeight(), 680);
    }

    private void repositionSlots() {
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        slots.removeIf(SlotData::isRental);

        parkingSlots.clear();

        int panelW = effectiveWidth();
        int panelH = effectiveHeight();

        // Keep 7 columns centered between the left and right vertical perimeter roads
        int sideRoadSpace = 140;
        int usableGridW = Math.max(640, panelW - sideRoadSpace * 2);
        cellWidth = Math.max(78, Math.min(114, (usableGridW - (GRID_COLS - 1) * HORIZONTAL_GAP) / GRID_COLS));
        int totalGridW = GRID_COLS * cellWidth + (GRID_COLS - 1) * HORIZONTAL_GAP;
        int startX = (panelW - totalGridW) / 2;

        // 3 bays of 2 rows each (6 rows total) separated by 2 horizontal driving lanes
        int topHeader = 48;
        int bottomPad = 24;
        int totalVerticalFixed = topHeader + bottomPad + (2 * ROAD_HEIGHT) + (5 * ROW_GAP) + 28;
        cellHeight = Math.max(54, Math.min(72, (panelH - totalVerticalFixed) / 6));

        int bay1Row0Y = topHeader;
        int bay1Row1Y = bay1Row0Y + cellHeight + ROW_GAP;
        int road1Y = bay1Row1Y + cellHeight + 14;
        int bay2Row0Y = road1Y + ROAD_HEIGHT + 14;
        int bay2Row1Y = bay2Row0Y + cellHeight + ROW_GAP;
        int road2Y = bay2Row1Y + cellHeight + 14;
        int bay3Row0Y = road2Y + ROAD_HEIGHT + 14;
        int bay3Row1Y = bay3Row0Y + cellHeight + ROW_GAP;

        int[] rowY = {bay1Row0Y, bay1Row1Y, bay2Row0Y, bay2Row1Y, bay3Row0Y, bay3Row1Y};

        int slotIndex = 0;
        for (int r = 0; r < 6 && slotIndex < slots.size(); r++) {
            for (int c = 0; c < GRID_COLS && slotIndex < slots.size(); c++) {
                int x = startX + c * (cellWidth + HORIZONTAL_GAP);
                int y = rowY[r];
                parkingSlots.add(new ParkingSlotComponent(slots.get(slotIndex++), x, y, cellWidth, cellHeight, dao));
            }
        }

        // Handle any extra rows gracefully if >42 slots exist
        int extraRow = 6;
        while (slotIndex < slots.size()) {
            int y = bay3Row1Y + (extraRow - 5) * (cellHeight + ROW_GAP);
            for (int c = 0; c < GRID_COLS && slotIndex < slots.size(); c++) {
                int x = startX + c * (cellWidth + HORIZONTAL_GAP);
                parkingSlots.add(new ParkingSlotComponent(slots.get(slotIndex++), x, y, cellWidth, cellHeight, dao));
            }
            extraRow++;
        }

        // Place Entry on the left access road and Exit on the right access road
        int leftLaneX = Math.max(24, startX - ROAD_WIDTH - 36);
        int rightLaneX = Math.min(panelW - 64, startX + totalGridW + ROAD_WIDTH + 20);
        if (entryPoint != null) {
            entryPoint.setBounds(leftLaneX - 8, road1Y - 4, 50, 50);
        }
        if (exitPoint != null) {
            exitPoint.setBounds(rightLaneX - 8, road2Y - 4, 50, 50);
        }
    }

    private void updateRoadLayout() {
        roads.clear();

        int panelW = effectiveWidth();
        int panelH = effectiveHeight();
        int sideRoadSpace = 140;
        int usableGridW = Math.max(640, panelW - sideRoadSpace * 2);
        int cw = Math.max(78, Math.min(114, (usableGridW - (GRID_COLS - 1) * HORIZONTAL_GAP) / GRID_COLS));
        int totalGridW = GRID_COLS * cw + (GRID_COLS - 1) * HORIZONTAL_GAP;
        int startX = (panelW - totalGridW) / 2;

        int topHeader = 48;
        int bottomPad = 24;
        int totalVerticalFixed = topHeader + bottomPad + (2 * ROAD_HEIGHT) + (5 * ROW_GAP) + 28;
        int ch = Math.max(54, Math.min(72, (panelH - totalVerticalFixed) / 6));

        int bay1Row1Y = topHeader + ch + ROW_GAP;
        int road1Y = bay1Row1Y + ch + 14;
        int bay2Row1Y = road1Y + ROAD_HEIGHT + 14 + ch + ROW_GAP;
        int road2Y = bay2Row1Y + ch + 14;

        int leftRoadX = Math.max(62, startX - ROAD_WIDTH - 16);
        int rightRoadX = Math.min(panelW - ROAD_WIDTH - 62, startX + totalGridW + 16);
        int horizRoadX = leftRoadX;
        int horizRoadW = (rightRoadX + ROAD_WIDTH) - leftRoadX;

        // Upper and lower main horizontal driving aisles between the 3 parking bays
        roads.add(new RoadComponent(horizRoadX, road1Y, horizRoadW, ROAD_HEIGHT, SmartRoadType.MAIN, SmartDirection.HORIZONTAL));
        roads.add(new RoadComponent(horizRoadX, road2Y, horizRoadW, ROAD_HEIGHT, SmartRoadType.MAIN, SmartDirection.HORIZONTAL));

        // Left and right vertical connector roads linking all bays to Entry & Exit
        int vertTop = topHeader;
        int vertHeight = Math.max(200, (road2Y + ROAD_HEIGHT + 14 + ch * 2 + ROW_GAP) - vertTop);
        roads.add(new RoadComponent(leftRoadX, vertTop, ROAD_WIDTH, vertHeight, SmartRoadType.CONNECTOR, SmartDirection.VERTICAL));
        roads.add(new RoadComponent(rightRoadX, vertTop, ROAD_WIDTH, vertHeight, SmartRoadType.CONNECTOR, SmartDirection.VERTICAL));

        // Ensure preferred size covers content cleanly for scrollbars on smaller screens
        int neededHeight = road2Y + ROAD_HEIGHT + 14 + ch * 2 + ROW_GAP + bottomPad;
        int neededWidth = rightRoadX + ROAD_WIDTH + 72;
        setPreferredSize(new Dimension(Math.max(1020, neededWidth), Math.max(660, neededHeight)));
    }
    
    public void reload() {
        updateRoadLayout();
        repositionSlots();
        revalidate();
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Point mousePos = e.getPoint();
        for (ParkingSlotComponent slot : parkingSlots) {
            if (slot.contains(mousePos)) {
                return slot.getTooltipText();
            }
        }
        if (entryPoint != null && entryPoint.contains(mousePos)) {
            return "Floor " + floor + " Entry Gate (click for info)";
        }
        if (exitPoint != null && exitPoint.contains(mousePos)) {
            return "Floor " + floor + " Exit Gate (click for info)";
        }
        return null;
    }

    private void handleMouseClick(MouseEvent e) {
        Point mousePos = e.getPoint();

        // Check parking slots
        for (ParkingSlotComponent slot : parkingSlots) {
            if (slot.contains(mousePos)) {
                slot.handleClick(e);
                return;
            }
        }

        // Check entry/exit points
        if (entryPoint != null && entryPoint.contains(mousePos)) {
            JOptionPane.showMessageDialog(this, "Entry Point for Floor " + floor, "Entry", JOptionPane.INFORMATION_MESSAGE);
        } else if (exitPoint != null && exitPoint.contains(mousePos)) {
            JOptionPane.showMessageDialog(this, "Exit Point for Floor " + floor, "Exit", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearHoverStates() {
        boolean changed = false;
        for (ParkingSlotComponent slot : parkingSlots) {
            if (slot.isHovered()) {
                slot.setHovered(false);
                changed = true;
            }
        }
        if (entryPoint != null && entryPoint.isHovered()) {
            entryPoint.setHovered(false);
            changed = true;
        }
        if (exitPoint != null && exitPoint.isHovered()) {
            exitPoint.setHovered(false);
            changed = true;
        }
        setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        if (changed) repaint();
    }

    private void handleMouseMove(MouseEvent e) {
        Point mousePos = e.getPoint();
        boolean changed = false;
        boolean overInteractive = false;

        for (ParkingSlotComponent slot : parkingSlots) {
            boolean isOverSlot = slot.contains(mousePos);
            if (isOverSlot) overInteractive = true;
            if (isOverSlot != slot.isHovered()) {
                slot.setHovered(isOverSlot);
                changed = true;
            }
        }

        if (entryPoint != null) {
            boolean overEntry = entryPoint.contains(mousePos);
            if (overEntry) overInteractive = true;
            if (overEntry != entryPoint.isHovered()) {
                entryPoint.setHovered(overEntry);
                changed = true;
            }
        }

        if (exitPoint != null) {
            boolean overExit = exitPoint.contains(mousePos);
            if (overExit) overInteractive = true;
            if (overExit != exitPoint.isHovered()) {
                exitPoint.setHovered(overExit);
                changed = true;
            }
        }

        setCursor(new Cursor(overInteractive ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        if (changed) repaint();
    }
}


/**
 * Interactive Parking Slot Component
 */
class ParkingSlotComponent {
    private SlotData slot;
    private ParkingSlotDAO dao;
    private int x, y, width, height;
    private boolean isHovered = false;
    private Color currentColor;
    private Color hoverOverlay = new Color(255, 255, 255, 40);
    
    // Status colors
    private static final Color FREE = new Color(76, 175, 80);
    private static final Color OCCUPIED = new Color(244, 67, 54);
    private static final Color RESERVED = new Color(255, 193, 7);
    private static final Color CHARGING = new Color(33, 150, 243);
    private static final Color DISABLED = new Color(156, 39, 176);
    
    public ParkingSlotComponent(SlotData slot, int x, int y, int width, int height, ParkingSlotDAO dao) {
        this.slot = slot;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.dao = dao;
        this.currentColor = getStatusColor();
    }
    
    public void draw(Graphics2D g2d) {
        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 20));
        g2d.fillRoundRect(x + 2, y + 2, width, height, 10, 10);
        
        // Draw slot background
        Color bgColor = isHovered ? currentColor.brighter() : currentColor;
        g2d.setColor(bgColor);
        g2d.fillRoundRect(x, y, width, height, 10, 10);
        
        // Draw border
        g2d.setColor(bgColor.darker());
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 10, 10);
        
        // Draw hover effect
        if (isHovered) {
            g2d.setColor(hoverOverlay);
            g2d.fillRoundRect(x, y, width, height, 10, 10);
        }
        
        // Draw slot number - BIG AND BOLD
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2d.getFontMetrics();
        
        // Slot name on first line
        String text = slot.getSlotName();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        int textY = y + (height + fm.getAscent()) / 2 - 5;
        g2d.drawString(text, textX, textY);
        
        // Floor number on second line (if different from 1)
        if (slot.getFloor() != 1) {
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2d.setColor(new Color(255, 255, 255, 200));
            String floorText = "F" + slot.getFloor();
            fm = g2d.getFontMetrics();
            int floorTextX = x + (width - fm.stringWidth(floorText)) / 2;
            int floorTextY = y + (height + fm.getAscent()) / 2 + 10;
            g2d.drawString(floorText, floorTextX, floorTextY);
        }
        
        // Draw status indicator
        drawStatusIcon(g2d);
    }
    
    private void drawStatusIcon(Graphics2D g2d) {
        int iconSize = 16;
        int iconX = x + width - iconSize - 5;
        int iconY = y + 5;
        
        if (slot.isOccupied()) {
            // Draw car icon
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(iconX + 2, iconY + 6, 10, 4, 2, 2);
            g2d.fillOval(iconX, iconY + 5, 3, 3);
            g2d.fillOval(iconX + 11, iconY + 5, 3, 3);
        } else if (slot.isCharging()) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString("⚡", iconX, iconY + 13);
        } else if (slot.getSlotType() != null && slot.getSlotType().equals("DISABLED")) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString("♿", iconX, iconY + 13);
        }
    }
    
    private Color getStatusColor() {
        if (slot.isReserved()) return RESERVED;
        if (slot.isOccupied()) return OCCUPIED;
        if (slot.isCharging()) return CHARGING;
        if (slot.getSlotType() != null && slot.getSlotType().equals("DISABLED")) return DISABLED;
        return FREE;
    }
    
    public boolean contains(Point p) {
        return p.x >= x && p.x <= x + width && p.y >= y && p.y <= y + height;
    }
    
    public boolean isVisible() {
        return true;
    }
    
    public void handleClick(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
            showSlotActions();
        } else if (SwingUtilities.isRightMouseButton(e)) {
            showContextMenu(e);
        }
    }

    public void setHovered(boolean hovered) {
        this.isHovered = hovered;
    }

    public boolean isHovered() {
        return isHovered;
    }

    public String getTooltipText() {
        StringBuilder sb = new StringBuilder("<html><b>" + slot.getSlotName() + "</b><br>");
        sb.append("Status: ").append(slot.getStatus()).append("<br>");
        sb.append("Type: ").append(slot.getSlotType()).append("<br>");
        if (slot.isOccupied()) {
            sb.append("Vehicle: ").append(slot.getVehicleNumber()).append("<br>");
            sb.append("Ticket: ").append(slot.getTicketId()).append("<br>");
        }
        if (slot.isReserved()) {
            sb.append("Reserved by: ").append(slot.getReserver()).append("<br>");
        }
        sb.append("<i>Click for actions</i></html>");
        return sb.toString();
    }
    
    private void showSlotActions() {
        String[] actions = {"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation", "View Details"};
        String choice = (String) JOptionPane.showInputDialog(null,
            "Action for " + slot.getSlotName(), "Slot Actions",
            JOptionPane.QUESTION_MESSAGE, null, actions, actions[0]);
        
        if (choice != null) {
            executeAction(choice);
        }
    }
    
    private void showContextMenu(MouseEvent e) {
        JPopupMenu menu = new JPopupMenu();
        
        String[] actions = {"Vehicle Entry", "Vehicle Exit", "Reserve", "Release Reservation"};
        for (String action : actions) {
            JMenuItem item = new JMenuItem(action);
            item.addActionListener(evt -> executeAction(action));
            menu.add(item);
        }
        
        menu.addSeparator();
        
        JMenuItem details = new JMenuItem("View Details");
        details.addActionListener(evt -> showSlotDetails());
        menu.add(details);
        
        menu.show((Component) e.getSource(), e.getX(), e.getY());
    }
    
    private void executeAction(String action) {
        switch (action) {
            case "Vehicle Entry": handleEntry(); break;
            case "Vehicle Exit": handleExit(); break;
            case "Reserve": handleReserve(); break;
            case "Release Reservation": handleRelease(); break;
            case "View Details": showSlotDetails(); break;
        }
    }
    
    private void handleEntry() {
        if (slot.isOccupied()) {
            JOptionPane.showMessageDialog(null, "Slot already occupied.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String vehicle = JOptionPane.showInputDialog(null, "Enter Vehicle Number:", "Vehicle Entry", JOptionPane.QUESTION_MESSAGE);
        if (vehicle == null || vehicle.trim().isEmpty()) return;
        
        String ticket = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        dao.assignVehicle(slot.getSlotId(), vehicle.trim(), ticket);
        
        JOptionPane.showMessageDialog(null, "Vehicle entered.\nTicket: " + ticket, "Success", JOptionPane.INFORMATION_MESSAGE);
        updateSlotData();
    }
    
    private void handleExit() {
        if (!slot.isOccupied()) {
            JOptionPane.showMessageDialog(null, "Slot not occupied.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String ticket = JOptionPane.showInputDialog(null, "Enter Ticket ID:", "Vehicle Exit", JOptionPane.QUESTION_MESSAGE);
        if (ticket == null || ticket.trim().isEmpty()) return;
        
        boolean success = dao.releaseVehicle(slot.getSlotId(), ticket.trim());
        JOptionPane.showMessageDialog(null, success ? "Vehicle exited." : "Invalid Ticket ID.", 
            success ? "Success" : "Error", JOptionPane.INFORMATION_MESSAGE);
        updateSlotData();
    }
    
    private void handleReserve() {
        if (slot.isOccupied()) {
            JOptionPane.showMessageDialog(null, "Slot is occupied. Cannot reserve.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String name = JOptionPane.showInputDialog(null, "Reserve for (name):", "Reserve Slot", JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        
        dao.reserveSlot(slot.getSlotId(), name.trim());
        JOptionPane.showMessageDialog(null, "Reserved for " + name.trim(), "Success", JOptionPane.INFORMATION_MESSAGE);
        updateSlotData();
    }
    
    private void handleRelease() {
        if (!slot.isReserved()) {
            JOptionPane.showMessageDialog(null, "Slot is not reserved.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        dao.releaseReservation(slot.getSlotId());
        JOptionPane.showMessageDialog(null, "Reservation released.", "Success", JOptionPane.INFORMATION_MESSAGE);
        updateSlotData();
    }
    
    private void showSlotDetails() {
        String details = "<html><b>Slot Details</b><br>" +
            "Name: " + slot.getSlotName() + "<br>" +
            "Status: " + slot.getStatus() + "<br>" +
            "Floor: " + slot.getFloor() + "<br>" +
            (slot.isOccupied() ? "Vehicle: " + slot.getVehicleNumber() + "<br>Ticket: " + slot.getTicketId() + "<br>" : "") +
            (slot.isReserved() ? "Reserved by: " + slot.getReserver() + "<br>" : "") +
            "</html>";
        
        JOptionPane.showMessageDialog(null, details, "Slot Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void updateSlotData() {
        SlotData fresh = dao.getSlot(slot.getSlotId());
        if (fresh != null) {
            slot = fresh;
            currentColor = getStatusColor();
            AppEvents.fireDataChanged();
        }
    }
}

/**
 * Road Component - Renders roads and paths
 */
class RoadComponent {
    private int x, y, width, height;
    private SmartRoadType type;
    private SmartDirection direction;
    private boolean visible = true;
    private Color roadColor;
    
    public RoadComponent(int x, int y, int width, int height, SmartRoadType type, SmartDirection direction) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = type;
        this.direction = direction;
        this.roadColor = getRoadColor();
    }
    
    public void draw(Graphics2D g2d) {
        // Draw road shadow
        g2d.setColor(new Color(0, 0, 0, 15));
        g2d.fillRoundRect(x + 1, y + 1, width, height, 8, 8);
        
        // Draw road
        g2d.setColor(roadColor);
        g2d.fillRoundRect(x, y, width, height, 8, 8);
        
        // Draw lane markings
        drawLaneMarkings(g2d);
        
        // Draw directional arrow
        drawSmartDirectionalArrow(g2d);
    }
    
    private void drawLaneMarkings(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        if (direction == SmartDirection.HORIZONTAL) {
            for (int i = x + 20; i < x + width; i += 40) {
                g2d.drawLine(i, y + height/2, i + 20, y + height/2);
            }
        } else {
            for (int i = y + 20; i < y + height; i += 40) {
                g2d.drawLine(x + width/2, i, x + width/2, i + 20);
            }
        }
    }
    
    private void drawSmartDirectionalArrow(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        int centerX = x + width / 2;
        int centerY = y + height / 2;

        if (direction == SmartDirection.HORIZONTAL) {
            // Right-pointing arrow
            int[] xPoints = {centerX + 8, centerX - 6, centerX - 6};
            int[] yPoints = {centerY, centerY - 6, centerY + 6};
            g2d.fillPolygon(xPoints, yPoints, 3);
        } else {
            // Down-pointing arrow
            int[] xPoints = {centerX, centerX - 6, centerX + 6};
            int[] yPoints = {centerY + 8, centerY - 6, centerY - 6};
            g2d.fillPolygon(xPoints, yPoints, 3);
        }
    }
    
    private Color getRoadColor() {
        switch (type) {
            case MAIN: return new Color(90, 90, 95);
            case CONNECTOR: return new Color(85, 85, 90);
            default: return new Color(80, 80, 85);
        }
    }
    
    public boolean isVisible() { return visible; }

    // Accessors for layout calculations
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidthVal() { return width; }
    public int getHeightVal() { return height; }
    public SmartRoadType getType() { return type; }
}

/**
 * Entry/Exit Component
 */
class EntryExitComponent extends JComponent {
    private String label;
    private boolean isEntry;
    private boolean isHovered = false;
    private boolean visible = true;
    
    public EntryExitComponent(String label, boolean isEntry) {
        this.label = label;
        this.isEntry = isEntry;
    }
    
    public void draw(Graphics2D g2d) {
        if (!visible) return;

        int bx = getX();
        int by = getY();
        int size = Math.min(getWidth(), getHeight());

        Color bgColor = isEntry ? new Color(76, 175, 80) : new Color(244, 67, 54);
        if (isHovered) bgColor = bgColor.brighter();

        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillOval(bx + 2, by + 2, size, size);

        // Draw background
        g2d.setColor(bgColor);
        g2d.fillOval(bx, by, size, size);

        // Draw border
        g2d.setColor(bgColor.darker());
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(bx, by, size, size);

        // Draw label
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = bx + (size - fm.stringWidth(label)) / 2;
        int textY = by + (size + fm.getAscent()) / 2 - 2;
        g2d.drawString(label, textX, textY);
    }

    public void setHovered(boolean hovered) {
        this.isHovered = hovered;
    }

    public boolean isHovered() {
        return isHovered;
    }
    
    public boolean contains(Point p) {
        return getBounds().contains(p);
    }
}

