import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Realistic Parking Floor Panel with comprehensive visual elements
 * Features: Entry/Exit points, road paths, directional arrows, intersections,
 * painted lanes, pedestrian crossings, ramps, decorative elements
 */
public class RealisticParkingFloorPanel extends JPanel {
    private final ParkingSlotDAO dao;
    private final int floor;
    private final Runnable listener = this::reload;
    
    // Layout constants
    private static final int SLOT_WIDTH = 60;
    private static final int SLOT_HEIGHT = 30;
    private static final int LANE_WIDTH = 25;
    private static final int MAIN_ROAD_WIDTH = 40;
    private static final int PADDING = 20;
    
    // Visual elements
    private List<ParkingSlot> parkingSlots = new ArrayList<>();
    private List<RoadPath> roadPaths = new ArrayList<>();
    private List<DecorativeElement> decorations = new ArrayList<>();
    private EntryExitPoint entryPoint, exitPoint;
    private List<PedestrianCrossing> crossings = new ArrayList<>();
    private List<Ramp> ramps = new ArrayList<>();
    
    public RealisticParkingFloorPanel(ParkingSlotDAO dao, int floor) {
        this.dao = dao;
        this.floor = floor;
        setPreferredSize(new Dimension(1200, 800));
        setBackground(new Color(45, 45, 45)); // Dark asphalt color
        setLayout(null);
        
        initializeFloorPlan();
        reload();
        AppEvents.addListener(listener);
    }
    
    private void initializeFloorPlan() {
        // Create entry and exit points
        entryPoint = new EntryExitPoint(50, 400, "ENTRANCE", true);
        exitPoint = new EntryExitPoint(1100, 400, "EXIT", false);
        
        // Create main road paths
        createMainRoads();
        
        // Create parking lanes
        createParkingLanes();
        
        // Create pedestrian crossings
        createPedestrianCrossings();
        
        // Create ramps (if multi-floor)
        if (floor > 1) {
            createRamps();
        }
        
        // Create decorative elements
        createDecorations();
    }
    
    private void createMainRoads() {
        // Main horizontal road through the center
        roadPaths.add(new RoadPath(50, 380, 1050, 40, RoadType.MAIN_ROAD, Direction.HORIZONTAL));
        
        // Vertical connecting roads
        roadPaths.add(new RoadPath(200, 50, 25, 300, RoadType.CONNECTOR, Direction.VERTICAL));
        roadPaths.add(new RoadPath(400, 50, 25, 300, RoadType.CONNECTOR, Direction.VERTICAL));
        roadPaths.add(new RoadPath(600, 50, 25, 300, RoadType.CONNECTOR, Direction.VERTICAL));
        roadPaths.add(new RoadPath(800, 50, 25, 300, RoadType.CONNECTOR, Direction.VERTICAL));
        roadPaths.add(new RoadPath(1000, 50, 25, 300, RoadType.CONNECTOR, Direction.VERTICAL));
        
        // Upper and lower horizontal roads
        roadPaths.add(new RoadPath(200, 50, 800, 25, RoadType.SECONDARY, Direction.HORIZONTAL));
        roadPaths.add(new RoadPath(200, 425, 800, 25, RoadType.SECONDARY, Direction.HORIZONTAL));
    }
    
    private void createParkingLanes() {
        // Create parking slots in realistic layout
        int slotId = 1;
        
        // Top section - horizontal parking
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 12; col++) {
                int x = 250 + col * (SLOT_WIDTH + 10);
                int y = 100 + row * (SLOT_HEIGHT + 15);
                
                ParkingSlot slot = new ParkingSlot(x, y, SLOT_WIDTH, SLOT_HEIGHT, 
                    "F" + floor + "P" + slotId++, ParkingSlotType.STANDARD);
                parkingSlots.add(slot);
            }
        }
        
        // Bottom section - horizontal parking
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 12; col++) {
                int x = 250 + col * (SLOT_WIDTH + 10);
                int y = 500 + row * (SLOT_HEIGHT + 15);
                
                ParkingSlot slot = new ParkingSlot(x, y, SLOT_WIDTH, SLOT_HEIGHT, 
                    "F" + floor + "P" + slotId++, ParkingSlotType.STANDARD);
                parkingSlots.add(slot);
            }
        }
        
        // Add some charging stations
        for (int i = 0; i < 8; i++) {
            ParkingSlot chargingSlot = parkingSlots.get(i * 5);
            chargingSlot.setType(ParkingSlotType.CHARGING);
        }
        
        // Add some disabled parking
        for (int i = 0; i < 4; i++) {
            ParkingSlot disabledSlot = parkingSlots.get(i * 8 + 2);
            disabledSlot.setType(ParkingSlotType.DISABLED);
        }
    }
    
    private void createPedestrianCrossings() {
        crossings.add(new PedestrianCrossing(200, 380, 25, 40));
        crossings.add(new PedestrianCrossing(400, 380, 25, 40));
        crossings.add(new PedestrianCrossing(600, 380, 25, 40));
        crossings.add(new PedestrianCrossing(800, 380, 25, 40));
        crossings.add(new PedestrianCrossing(1000, 380, 25, 40));
    }
    
    private void createRamps() {
        ramps.add(new Ramp(100, 200, 80, 40, "UP", floor - 1));
        ramps.add(new Ramp(100, 500, 80, 40, "DOWN", floor + 1));
    }
    
    private void createDecorations() {
        // Trees
        decorations.add(new DecorativeElement(150, 150, DecorativeType.TREE));
        decorations.add(new DecorativeElement(150, 600, DecorativeType.TREE));
        decorations.add(new DecorativeElement(1050, 150, DecorativeType.TREE));
        decorations.add(new DecorativeElement(1050, 600, DecorativeType.TREE));
        
        // Lighting
        decorations.add(new DecorativeElement(300, 80, DecorativeType.LIGHTING));
        decorations.add(new DecorativeElement(500, 80, DecorativeType.LIGHTING));
        decorations.add(new DecorativeElement(700, 80, DecorativeType.LIGHTING));
        decorations.add(new DecorativeElement(900, 80, DecorativeType.LIGHTING));
        
        // Signage
        decorations.add(new DecorativeElement(300, 200, DecorativeType.SIGNAGE));
        decorations.add(new DecorativeElement(600, 200, DecorativeType.SIGNAGE));
        decorations.add(new DecorativeElement(900, 200, DecorativeType.SIGNAGE));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Draw background with texture
        drawBackground(g2d);
        
        // Draw road paths
        drawRoadPaths(g2d);
        
        // Draw parking slots
        drawParkingSlots(g2d);
        
        // Draw entry/exit points
        drawEntryExitPoints(g2d);
        
        // Draw pedestrian crossings
        drawPedestrianCrossings(g2d);
        
        // Draw ramps
        drawRamps(g2d);
        
        // Draw decorative elements
        drawDecorations(g2d);
        
        // Draw directional arrows
        drawDirectionalArrows(g2d);
        
        // Draw lane markings
        drawLaneMarkings(g2d);
        
        // Draw floor information
        drawFloorInfo(g2d);
        
        g2d.dispose();
    }
    
    private void drawBackground(Graphics2D g2d) {
        // Create asphalt-like background with subtle pattern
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
    
    private void drawRoadPaths(Graphics2D g2d) {
        for (RoadPath road : roadPaths) {
            road.draw(g2d);
        }
    }
    
    private void drawParkingSlots(Graphics2D g2d) {
        for (ParkingSlot slot : parkingSlots) {
            slot.draw(g2d);
        }
    }
    
    private void drawEntryExitPoints(Graphics2D g2d) {
        entryPoint.draw(g2d);
        exitPoint.draw(g2d);
    }
    
    private void drawPedestrianCrossings(Graphics2D g2d) {
        for (PedestrianCrossing crossing : crossings) {
            crossing.draw(g2d);
        }
    }
    
    private void drawRamps(Graphics2D g2d) {
        for (Ramp ramp : ramps) {
            ramp.draw(g2d);
        }
    }
    
    private void drawDecorations(Graphics2D g2d) {
        for (DecorativeElement decoration : decorations) {
            decoration.draw(g2d);
        }
    }
    
    private void drawDirectionalArrows(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(3));
        
        // Draw arrows on main road
        for (int x = 100; x < 1000; x += 80) {
            drawArrow(g2d, x, 400, 0); // Right arrow
        }
        
        // Draw arrows on vertical roads
        for (int x = 200; x <= 1000; x += 200) {
            for (int y = 100; y < 350; y += 60) {
                drawArrow(g2d, x + 12, y, Math.PI / 2); // Down arrow
            }
        }
    }
    
    private void drawArrow(Graphics2D g2d, int x, int y, double angle) {
        int[] xPoints = {x - 8, x + 8, x};
        int[] yPoints = {y - 8, y - 8, y + 8};
        
        AffineTransform transform = g2d.getTransform();
        g2d.translate(x, y);
        g2d.rotate(angle);
        g2d.translate(-x, -y);
        
        g2d.fillPolygon(xPoints, yPoints, 3);
        g2d.setTransform(transform);
    }
    
    private void drawLaneMarkings(Graphics2D g2d) {
        g2d.setColor(Color.YELLOW);
        g2d.setStroke(new BasicStroke(2));
        
        // Draw lane dividers
        for (int x = 250; x < 1050; x += 150) {
            for (int y = 100; y < 400; y += 5) {
                g2d.drawLine(x, y, x, y + 2);
            }
        }
        
        // Draw parking slot dividers
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(1));
        for (ParkingSlot slot : parkingSlots) {
            g2d.drawRect(slot.x, slot.y, slot.width, slot.height);
        }
    }
    
    private void drawFloorInfo(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString("FLOOR " + floor, 50, 50);
        
        // Draw legend
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        int legendY = 50;
        g2d.drawString("Legend:", 50, legendY += 20);
        g2d.setColor(Color.GREEN);
        g2d.fillRect(50, legendY + 5, 15, 10);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Available", 70, legendY + 15);
        
        g2d.setColor(Color.RED);
        g2d.fillRect(50, legendY + 20, 15, 10);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Occupied", 70, legendY + 30);
        
        g2d.setColor(Color.YELLOW);
        g2d.fillRect(50, legendY + 35, 15, 10);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Reserved", 70, legendY + 45);
        
        g2d.setColor(Color.CYAN);
        g2d.fillRect(50, legendY + 50, 15, 10);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Charging", 70, legendY + 60);
        
        g2d.setColor(Color.MAGENTA);
        g2d.fillRect(50, legendY + 65, 15, 10);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Disabled", 70, legendY + 75);
    }
    
    public void reload() {
        // Update slot data from database
        List<SlotData> slots = dao.getSlotsForFloor(floor);
        slots.removeIf(SlotData::isRental);
        
        // Update parking slot statuses
        for (int i = 0; i < Math.min(slots.size(), parkingSlots.size()); i++) {
            SlotData slotData = slots.get(i);
            ParkingSlot parkingSlot = parkingSlots.get(i);
            parkingSlot.updateFromSlotData(slotData);
        }
        
        repaint();
    }
    
    // Inner classes for modular components
    
    static class ParkingSlot {
        int x, y, width, height;
        String name;
        ParkingSlotType type;
        SlotStatus status;
        String vehicleNumber;
        String ticketId;
        
        public ParkingSlot(int x, int y, int width, int height, String name, ParkingSlotType type) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.name = name;
            this.type = type;
            this.status = SlotStatus.FREE;
        }
        
        public void setType(ParkingSlotType type) {
            this.type = type;
        }
        
        public void updateFromSlotData(SlotData slotData) {
            this.name = slotData.getSlotName();
            this.vehicleNumber = slotData.getVehicleNumber();
            this.ticketId = slotData.getTicketId();
            
            if (slotData.isOccupied()) {
                this.status = SlotStatus.OCCUPIED;
            } else if (slotData.isReserved()) {
                this.status = SlotStatus.RESERVED;
            } else {
                this.status = SlotStatus.FREE;
            }
        }
        
        public void draw(Graphics2D g2d) {
            // Draw slot background with shadow
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillRoundRect(x + 2, y + 2, width, height, 5, 5);
            
            // Draw slot based on status and type
            Color slotColor = getSlotColor();
            g2d.setColor(slotColor);
            g2d.fillRoundRect(x, y, width, height, 5, 5);
            
            // Draw border
            g2d.setColor(slotColor.darker());
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x, y, width, height, 5, 5);
            
            // Draw slot number
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            FontMetrics fm = g2d.getFontMetrics();
            int textX = x + (width - fm.stringWidth(name)) / 2;
            int textY = y + (height + fm.getAscent()) / 2;
            g2d.drawString(name, textX, textY);
            
            // Draw type indicator
            if (type == ParkingSlotType.CHARGING) {
                g2d.setColor(Color.CYAN);
                g2d.fillOval(x + width - 12, y + 2, 8, 8);
            } else if (type == ParkingSlotType.DISABLED) {
                g2d.setColor(Color.MAGENTA);
                g2d.fillRect(x + width - 12, y + 2, 8, 8);
            }
        }
        
        private Color getSlotColor() {
            switch (status) {
                case OCCUPIED: return Color.RED;
                case RESERVED: return Color.YELLOW;
                case FREE: return Color.GREEN;
                default: return Color.GRAY;
            }
        }
    }
    
    static class RoadPath {
        int x, y, width, height;
        RoadType type;
        Direction direction;
        
        public RoadPath(int x, int y, int width, int height, RoadType type, Direction direction) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.type = type;
            this.direction = direction;
        }
        
        public void draw(Graphics2D g2d) {
            Color roadColor = getRoadColor();
            
            // Draw road with shadow
            g2d.setColor(new Color(0, 0, 0, 30));
            g2d.fillRoundRect(x + 1, y + 1, width, height, 8, 8);
            
            // Draw road
            g2d.setColor(roadColor);
            g2d.fillRoundRect(x, y, width, height, 8, 8);
            
            // Draw road markings
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2));
            if (direction == Direction.HORIZONTAL) {
                for (int i = x + 10; i < x + width; i += 20) {
                    g2d.drawLine(i, y + height/2, i + 10, y + height/2);
                }
            } else {
                for (int i = y + 10; i < y + height; i += 20) {
                    g2d.drawLine(x + width/2, i, x + width/2, i + 10);
                }
            }
        }
        
        private Color getRoadColor() {
            switch (type) {
                case MAIN_ROAD: return new Color(80, 80, 80);
                case SECONDARY: return new Color(70, 70, 70);
                case CONNECTOR: return new Color(60, 60, 60);
                default: return new Color(50, 50, 50);
            }
        }
    }
    
    static class EntryExitPoint {
        int x, y;
        String label;
        boolean isEntry;
        
        public EntryExitPoint(int x, int y, String label, boolean isEntry) {
            this.x = x;
            this.y = y;
            this.label = label;
            this.isEntry = isEntry;
        }
        
        public void draw(Graphics2D g2d) {
            Color color = isEntry ? Color.GREEN : Color.RED;
            
            // Draw background
            g2d.setColor(color);
            g2d.fillRoundRect(x - 30, y - 20, 60, 40, 10, 10);
            
            // Draw border
            g2d.setColor(color.darker());
            g2d.setStroke(new BasicStroke(3));
            g2d.drawRoundRect(x - 30, y - 20, 60, 40, 10, 10);
            
            // Draw label
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g2d.getFontMetrics();
            int textX = x - fm.stringWidth(label) / 2;
            int textY = y + fm.getAscent() / 2;
            g2d.drawString(label, textX, textY);
            
            // Draw arrow
            g2d.setStroke(new BasicStroke(4));
            if (isEntry) {
                drawArrow(g2d, x, y - 30, 0);
            } else {
                drawArrow(g2d, x, y - 30, Math.PI);
            }
        }
        
        private void drawArrow(Graphics2D g2d, int x, int y, double angle) {
            int[] xPoints = {x - 8, x + 8, x};
            int[] yPoints = {y - 8, y - 8, y + 8};
            
            AffineTransform transform = g2d.getTransform();
            g2d.translate(x, y);
            g2d.rotate(angle);
            g2d.translate(-x, -y);
            
            g2d.fillPolygon(xPoints, yPoints, 3);
            g2d.setTransform(transform);
        }
    }
    
    static class PedestrianCrossing {
        int x, y, width, height;
        
        public PedestrianCrossing(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        
        public void draw(Graphics2D g2d) {
            // Draw zebra crossing
            g2d.setColor(Color.WHITE);
            for (int i = 0; i < height; i += 8) {
                g2d.fillRect(x, y + i, width, 4);
            }
        }
    }
    
    static class Ramp {
        int x, y, width, height;
        String direction;
        int targetFloor;
        
        public Ramp(int x, int y, int width, int height, String direction, int targetFloor) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.direction = direction;
            this.targetFloor = targetFloor;
        }
        
        public void draw(Graphics2D g2d) {
            // Draw ramp background
            g2d.setColor(new Color(100, 100, 100));
            g2d.fillRoundRect(x, y, width, height, 10, 10);
            
            // Draw ramp border
            g2d.setColor(new Color(80, 80, 80));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x, y, width, height, 10, 10);
            
            // Draw direction text
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            FontMetrics fm = g2d.getFontMetrics();
            String text = direction + " F" + targetFloor;
            int textX = x + (width - fm.stringWidth(text)) / 2;
            int textY = y + (height + fm.getAscent()) / 2;
            g2d.drawString(text, textX, textY);
        }
    }
    
    static class DecorativeElement {
        int x, y;
        DecorativeType type;
        
        public DecorativeElement(int x, int y, DecorativeType type) {
            this.x = x;
            this.y = y;
            this.type = type;
        }
        
        public void draw(Graphics2D g2d) {
            switch (type) {
                case TREE:
                    // Draw tree trunk
                    g2d.setColor(new Color(139, 69, 19));
                    g2d.fillRect(x - 3, y - 10, 6, 20);
                    // Draw leaves
                    g2d.setColor(new Color(34, 139, 34));
                    g2d.fillOval(x - 15, y - 25, 30, 30);
                    break;
                    
                case LIGHTING:
                    // Draw pole
                    g2d.setColor(new Color(105, 105, 105));
                    g2d.fillRect(x - 2, y - 20, 4, 20);
                    // Draw light
                    g2d.setColor(Color.YELLOW);
                    g2d.fillOval(x - 8, y - 25, 16, 16);
                    g2d.setColor(Color.WHITE);
                    g2d.fillOval(x - 6, y - 23, 12, 12);
                    break;
                    
                case SIGNAGE:
                    // Draw sign post
                    g2d.setColor(new Color(105, 105, 105));
                    g2d.fillRect(x - 1, y - 15, 2, 15);
                    // Draw sign
                    g2d.setColor(Color.BLUE);
                    g2d.fillRect(x - 8, y - 15, 16, 10);
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 8));
                    g2d.drawString("P", x - 2, y - 6);
                    break;
            }
        }
    }
    
    // Enums for type safety
    enum ParkingSlotType {
        STANDARD, CHARGING, DISABLED
    }
    
    enum SlotStatus {
        FREE, OCCUPIED, RESERVED
    }
    
    enum RoadType {
        MAIN_ROAD, SECONDARY, CONNECTOR
    }
    
    enum Direction {
        HORIZONTAL, VERTICAL
    }
    
    enum DecorativeType {
        TREE, LIGHTING, SIGNAGE
    }
}
