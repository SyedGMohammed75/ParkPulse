import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Comprehensive Example: Modern Parking Floor with Modular Components
 * Demonstrates how to use all the enhanced components together
 */
public class ModernParkingFloorExample extends JPanel {
    private FloorPlanManager floorPlanManager;
    private ParkingSlotDAO dao;
    private int floor;
    private Runnable listener = this::reload;
    
    // UI Components
    private JButton addSlotButton, addRoadButton, addDecorationButton;
    private JButton removeComponentButton, toggleVisibilityButton;
    private JLabel statusLabel;
    
    public ModernParkingFloorExample(ParkingSlotDAO dao, int floor) {
        this.dao = dao;
        this.floor = floor;
        this.floorPlanManager = new FloorPlanManager();
        
        setPreferredSize(new Dimension(1200, 800));
        setBackground(new Color(45, 45, 45));
        setLayout(new BorderLayout());
        
        initializeFloorPlan();
        createControlPanel();
        reload();
        AppEvents.addListener(listener);
        
        // Add mouse listener for component interaction
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                FloorComponent component = floorPlanManager.getComponentAt(e.getX(), e.getY());
                if (component != null) {
                    handleComponentClick(component, e);
                }
            }
        });
    }
    
    private void initializeFloorPlan() {
        // Create entry and exit points
        floorPlanManager.addComponent(new EnhancedEntryExitPoint(
            "entry", 50, 400, "ENTRANCE", true));
        floorPlanManager.addComponent(new EnhancedEntryExitPoint(
            "exit", 1100, 400, "EXIT", false));
        
        // Create main road paths
        floorPlanManager.addComponent(new EnhancedRoadPath(
            "main_road", 50, 380, 1050, 40, RoadType.MAIN_ROAD, Direction.HORIZONTAL));
        
        // Create vertical connecting roads
        for (int i = 0; i < 5; i++) {
            int x = 200 + i * 200;
            floorPlanManager.addComponent(new EnhancedRoadPath(
                "vertical_" + i, x, 50, 25, 300, RoadType.CONNECTOR, Direction.VERTICAL));
        }
        
        // Create upper and lower horizontal roads
        floorPlanManager.addComponent(new EnhancedRoadPath(
            "upper_road", 200, 50, 800, 25, RoadType.SECONDARY, Direction.HORIZONTAL));
        floorPlanManager.addComponent(new EnhancedRoadPath(
            "lower_road", 200, 425, 800, 25, RoadType.SECONDARY, Direction.HORIZONTAL));
        
        // Create parking slots
        createParkingSlots();
        
        // Create decorative elements
        createDecorations();
        
        // Create pedestrian crossings
        createPedestrianCrossings();
    }
    
    private void createParkingSlots() {
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        slots.removeIf(SlotData::isRental);
        
        int slotIndex = 0;
        
        // Top section - horizontal parking
        for (int row = 0; row < 3 && slotIndex < slots.size(); row++) {
            for (int col = 0; col < 12 && slotIndex < slots.size(); col++) {
                int x = 250 + col * 70;
                int y = 100 + row * 45;
                
                SlotData slotData = slots.get(slotIndex);
                ParkingSlotType type = determineSlotType(slotData, slotIndex);
                
                floorPlanManager.addComponent(new EnhancedParkingSlot(
                    "slot_" + slotIndex, x, y, 60, 30, slotData, type));
                slotIndex++;
            }
        }
        
        // Bottom section - horizontal parking
        for (int row = 0; row < 3 && slotIndex < slots.size(); row++) {
            for (int col = 0; col < 12 && slotIndex < slots.size(); col++) {
                int x = 250 + col * 70;
                int y = 500 + row * 45;
                
                SlotData slotData = slots.get(slotIndex);
                ParkingSlotType type = determineSlotType(slotData, slotIndex);
                
                floorPlanManager.addComponent(new EnhancedParkingSlot(
                    "slot_" + slotIndex, x, y, 60, 30, slotData, type));
                slotIndex++;
            }
        }
    }
    
    private ParkingSlotType determineSlotType(SlotData slotData, int index) {
        // Add some charging stations
        if (index % 8 == 0) {
            return ParkingSlotType.CHARGING;
        }
        // Add some disabled parking
        if (index % 12 == 5) {
            return ParkingSlotType.DISABLED;
        }
        return ParkingSlotType.STANDARD;
    }
    
    private void createDecorations() {
        // Trees
        floorPlanManager.addComponent(new EnhancedDecorativeElement(
            "tree_1", 150, 150, DecorativeType.TREE));
        floorPlanManager.addComponent(new EnhancedDecorativeElement(
            "tree_2", 150, 600, DecorativeType.TREE));
        floorPlanManager.addComponent(new EnhancedDecorativeElement(
            "tree_3", 1050, 150, DecorativeType.TREE));
        floorPlanManager.addComponent(new EnhancedDecorativeElement(
            "tree_4", 1050, 600, DecorativeType.TREE));
        
        // Lighting
        for (int i = 0; i < 4; i++) {
            int x = 300 + i * 200;
            floorPlanManager.addComponent(new EnhancedDecorativeElement(
                "light_" + i, x, 80, DecorativeType.LIGHTING));
        }
        
        // Signage
        for (int i = 0; i < 3; i++) {
            int x = 300 + i * 300;
            floorPlanManager.addComponent(new EnhancedDecorativeElement(
                "sign_" + i, x, 200, DecorativeType.SIGNAGE));
        }
    }
    
    private void createPedestrianCrossings() {
        for (int i = 0; i < 5; i++) {
            int x = 200 + i * 200;
            floorPlanManager.addComponent(new PedestrianCrossingComponent(
                "crossing_" + i, x, 380, 25, 40));
        }
    }
    
    private void createControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(60, 60, 60));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Add component buttons
        addSlotButton = createControlButton("Add Slot", Color.GREEN);
        addSlotButton.addActionListener(e -> addNewParkingSlot());
        
        addRoadButton = createControlButton("Add Road", Color.BLUE);
        addRoadButton.addActionListener(e -> addNewRoad());
        
        addDecorationButton = createControlButton("Add Decoration", Color.ORANGE);
        addDecorationButton.addActionListener(e -> addNewDecoration());
        
        removeComponentButton = createControlButton("Remove Component", Color.RED);
        removeComponentButton.addActionListener(e -> removeSelectedComponent());
        
        toggleVisibilityButton = createControlButton("Toggle Visibility", Color.MAGENTA);
        toggleVisibilityButton.addActionListener(e -> toggleComponentVisibility());
        
        controlPanel.add(addSlotButton);
        controlPanel.add(addRoadButton);
        controlPanel.add(addDecorationButton);
        controlPanel.add(removeComponentButton);
        controlPanel.add(toggleVisibilityButton);
        
        // Status label
        statusLabel = new JLabel("Components: " + floorPlanManager.getComponentCount());
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        controlPanel.add(statusLabel);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    private JButton createControlButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setPreferredSize(new Dimension(140, 30));
        button.setFocusPainted(false);
        return button;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw background
        drawBackground(g2d);
        
        // Draw all floor plan components
        floorPlanManager.drawAll(g2d);
        
        // Draw floor information
        drawFloorInfo(g2d);
        
        // Draw legend
        drawLegend(g2d);
        
        g2d.dispose();
    }
    
    private void drawBackground(Graphics2D g2d) {
        // Create asphalt-like background
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(50, 50, 50),
            0, getHeight(), new Color(40, 40, 40)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Add subtle texture
        g2d.setColor(new Color(60, 60, 60));
        for (int x = 0; x < getWidth(); x += 20) {
            for (int y = 0; y < getHeight(); y += 20) {
                if ((x + y) % 40 == 0) {
                    g2d.fillOval(x, y, 2, 2);
                }
            }
        }
    }
    
    private void drawFloorInfo(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g2d.drawString("FLOOR " + floor, 50, 50);
        
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2d.drawString("Modern Parking Floor Plan", 200, 50);
    }
    
    private void drawLegend(Graphics2D g2d) {
        int legendX = 50;
        int legendY = getHeight() - 150;
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.drawString("Legend:", legendX, legendY);
        
        // Draw legend items
        String[] labels = {"Available", "Occupied", "Reserved", "Charging", "Disabled"};
        Color[] colors = {new Color(76, 175, 80), new Color(244, 67, 54), 
                         new Color(255, 193, 7), new Color(33, 150, 243), 
                         new Color(156, 39, 176)};
        
        for (int i = 0; i < labels.length; i++) {
            int y = legendY + 20 + i * 20;
            
            g2d.setColor(colors[i]);
            g2d.fillRoundRect(legendX, y - 8, 15, 10, 3, 3);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2d.drawString(labels[i], legendX + 20, y);
        }
    }
    
    private void handleComponentClick(FloorComponent component, MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) { // Left click
            // Handle slot interaction
            if (component instanceof EnhancedParkingSlot) {
                EnhancedParkingSlot slot = (EnhancedParkingSlot) component;
                showSlotActionDialog(slot);
            }
        } else if (e.getButton() == MouseEvent.BUTTON3) { // Right click
            // Show context menu
            showContextMenu(component, e.getX(), e.getY());
        }
    }
    
    private void showSlotActionDialog(EnhancedParkingSlot slot) {
        // Implementation for slot actions
        JOptionPane.showMessageDialog(this, 
            "Slot: " + slot.getId() + "\nStatus: " + slot.getStatus(),
            "Slot Information", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showContextMenu(FloorComponent component, int x, int y) {
        JPopupMenu contextMenu = new JPopupMenu();
        
        JMenuItem removeItem = new JMenuItem("Remove Component");
        removeItem.addActionListener(e -> {
            floorPlanManager.removeComponent(component.getId());
            updateStatus();
            repaint();
        });
        
        JMenuItem toggleItem = new JMenuItem("Toggle Visibility");
        toggleItem.addActionListener(e -> {
            component.setVisible(!component.isVisible());
            repaint();
        });
        
        contextMenu.add(removeItem);
        contextMenu.add(toggleItem);
        contextMenu.show(this, x, y);
    }
    
    private void addNewParkingSlot() {
        String id = "slot_" + System.currentTimeMillis();
        int x = 300 + (int)(Math.random() * 600);
        int y = 200 + (int)(Math.random() * 400);
        
        SlotData slotData = new SlotData(0, floor, 0, "FREE", "STANDARD", 
                                        null, null, null, "PENDING", null, 0.0, 0.0, 0.0);
        
        floorPlanManager.addComponent(new EnhancedParkingSlot(
            id, x, y, 60, 30, slotData, ParkingSlotType.STANDARD));
        
        updateStatus();
        repaint();
    }
    
    private void addNewRoad() {
        String id = "road_" + System.currentTimeMillis();
        int x = 200 + (int)(Math.random() * 600);
        int y = 200 + (int)(Math.random() * 400);
        
        floorPlanManager.addComponent(new EnhancedRoadPath(
            id, x, y, 100, 25, RoadType.SECONDARY, Direction.HORIZONTAL));
        
        updateStatus();
        repaint();
    }
    
    private void addNewDecoration() {
        String id = "decoration_" + System.currentTimeMillis();
        int x = 100 + (int)(Math.random() * 800);
        int y = 100 + (int)(Math.random() * 600);
        
        DecorativeType[] types = DecorativeType.values();
        DecorativeType type = types[(int)(Math.random() * types.length)];
        
        floorPlanManager.addComponent(new EnhancedDecorativeElement(
            id, x, y, type));
        
        updateStatus();
        repaint();
    }
    
    private void removeSelectedComponent() {
        String componentId = JOptionPane.showInputDialog(this, 
            "Enter component ID to remove:");
        if (componentId != null && !componentId.trim().isEmpty()) {
            floorPlanManager.removeComponent(componentId.trim());
            updateStatus();
            repaint();
        }
    }
    
    private void toggleComponentVisibility() {
        String componentId = JOptionPane.showInputDialog(this, 
            "Enter component ID to toggle visibility:");
        if (componentId != null && !componentId.trim().isEmpty()) {
            FloorComponent component = floorPlanManager.getComponent(componentId.trim());
            if (component != null) {
                component.setVisible(!component.isVisible());
                repaint();
            }
        }
    }
    
    private void updateStatus() {
        statusLabel.setText("Components: " + floorPlanManager.getComponentCount());
    }
    
    public void reload() {
        // Update slot data from database
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        slots.removeIf(SlotData::isRental);
        
        // Update parking slot components
        List<FloorComponent> slotComponents = floorPlanManager.getComponentsByType(EnhancedParkingSlot.class);
        for (int i = 0; i < Math.min(slots.size(), slotComponents.size()); i++) {
            EnhancedParkingSlot slot = (EnhancedParkingSlot) slotComponents.get(i);
            SlotData slotData = slots.get(i);
            slot.updateFromSlotData(slotData);
        }
        
        repaint();
    }
}

/**
 * Pedestrian Crossing Component
 */
class PedestrianCrossingComponent extends FloorComponent {
    public PedestrianCrossingComponent(String id, int x, int y, int width, int height) {
        super(id, x, y, width, height, 2);
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        if (!visible) return;
        
        // Draw zebra crossing
        g2d.setColor(Color.WHITE);
        for (int i = 0; i < height; i += 8) {
            g2d.fillRect(x, y + i, width, 4);
        }
        
        // Draw border
        g2d.setColor(Color.YELLOW);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, width, height);
    }
}
