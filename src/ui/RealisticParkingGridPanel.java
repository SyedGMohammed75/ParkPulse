import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RealisticParkingGridPanel extends JPanel {
    private final ParkingSlotDAO dao;
    private final int floor;
    private final Runnable listener = this::reload;
    
    // Grid dimensions for realistic layout
    private static final int GRID_ROWS = 8;
    private static final int GRID_COLS = 10;
    private static final int SLOT_SIZE = 80;
    private static final int PATH_WIDTH = 40;
    
    public RealisticParkingGridPanel(ParkingSlotDAO dao, int floor) {
        this.dao = dao;
        this.floor = floor;
        setLayout(null); // Use absolute positioning for realistic layout
        setPreferredSize(new Dimension(GRID_COLS * (SLOT_SIZE + PATH_WIDTH), GRID_ROWS * (SLOT_SIZE + PATH_WIDTH)));
        setBackground(new Color(240, 240, 240)); // Light gray for pathways
        reload();
        AppEvents.addListener(listener);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawPathways(g);
        drawLabels(g);
    }
    
    private void drawPathways(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Set pathway color
        g2d.setColor(new Color(200, 200, 200));
        g2d.setStroke(new BasicStroke(3));
        
        // Draw main horizontal pathways
        int panelWidth = getPreferredSize().width;
        int panelHeight = getPreferredSize().height;
        
        // Horizontal main pathway in the middle
        int midY = panelHeight / 2;
        g2d.fillRect(0, midY - PATH_WIDTH/2, panelWidth, PATH_WIDTH);
        
        // Vertical pathways between slot groups
        for (int col = 0; col < GRID_COLS; col += 4) {
            if (col > 0) {
                int x = col * (SLOT_SIZE + PATH_WIDTH/2) - PATH_WIDTH/2;
                g2d.fillRect(x, 0, PATH_WIDTH, panelHeight);
            }
        }
        
        // Draw directional arrows on pathways
        g2d.setColor(new Color(100, 100, 100));
        drawArrows(g2d);
    }
    
    private void drawArrows(Graphics2D g2d) {
        // Draw arrows on main horizontal pathway
        int midY = getPreferredSize().height / 2;
        int arrowSize = 8;
        
        for (int x = 50; x < getPreferredSize().width - 50; x += 100) {
            // Right arrow
            int[] xPoints = {x, x + arrowSize, x};
            int[] yPoints = {midY - arrowSize/2, midY, midY + arrowSize/2};
            g2d.fillPolygon(xPoints, yPoints, 3);
        }
    }
    
    private void drawLabels(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Draw section labels
        String[] sections = {"Section A", "Section B", "Section C"};
        int sectionWidth = getPreferredSize().width / 3;
        
        for (int i = 0; i < sections.length; i++) {
            int x = i * sectionWidth + sectionWidth/2 - 30;
            g2d.drawString(sections[i], x, 20);
        }
        
        // Draw entrance/exit labels
        g2d.setColor(new Color(0, 150, 0));
        g2d.drawString("ENTRANCE", 10, getPreferredSize().height - 10);
        g2d.setColor(new Color(150, 0, 0));
        g2d.drawString("EXIT", getPreferredSize().width - 50, getPreferredSize().height - 10);
    }
    
    public void reload() {
        removeAll();
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        
        // Filter out rental slots - they won't be shown in the grid
        slots.removeIf(SlotData::isRental);
        
        int slotIndex = 0;
        
        // Create realistic grouped layout
        for (int row = 0; row < GRID_ROWS && slotIndex < slots.size(); row++) {
            for (int col = 0; col < GRID_COLS && slotIndex < slots.size(); col++) {
                // Skip pathway areas
                if (isPathwayArea(row, col)) {
                    continue;
                }
                
                SlotData slot = slots.get(slotIndex++);
                SlotPanel slotPanel = new SlotPanel(slot, dao);
                
                // Calculate position with pathways
                int x = calculateSlotX(col);
                int y = calculateSlotY(row);
                
                slotPanel.setBounds(x, y, SLOT_SIZE, SLOT_SIZE);
                add(slotPanel);
            }
        }
        
        revalidate();
        repaint();
    }
    
    private boolean isPathwayArea(int row, int col) {
        // Main horizontal pathway in the middle
        if (row == GRID_ROWS / 2 || row == GRID_ROWS / 2 - 1) {
            return true;
        }
        
        // Vertical pathways between every 4 columns
        if (col > 0 && col % 4 == 0) {
            return true;
        }
        
        return false;
    }
    
    private int calculateSlotX(int col) {
        int groupIndex = col / 4;
        int positionInGroup = col % 4;
        
        // Account for pathways between groups
        return groupIndex * (4 * SLOT_SIZE + PATH_WIDTH) + positionInGroup * SLOT_SIZE + 10;
    }
    
    private int calculateSlotY(int row) {
        if (row < GRID_ROWS / 2) {
            // Upper section
            return row * SLOT_SIZE + 30;
        } else {
            // Lower section (account for middle pathway)
            return (row - 2) * SLOT_SIZE + 30 + PATH_WIDTH;
        }
    }
    
    // Method to get slot groups for better organization
    public java.util.Map<String, java.util.List<SlotData>> getSlotGroups() {
        java.util.Map<String, java.util.List<SlotData>> groups = new java.util.HashMap<>();
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        
        // Filter out rental slots
        slots.removeIf(SlotData::isRental);
        
        // Group slots by sections
        for (int i = 0; i < slots.size(); i++) {
            String section = "Section " + (char)('A' + (i / 12)); // 12 slots per section
            groups.computeIfAbsent(section, k -> new java.util.ArrayList<>()).add(slots.get(i));
        }
        
        return groups;
    }
}
