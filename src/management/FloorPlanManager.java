import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

/**
 * Modular Floor Plan Manager
 * Allows easy addition/removal of parking floor components
 */
public class FloorPlanManager {
    private List<FloorComponent> components = new ArrayList<>();
    private Map<String, FloorComponent> componentMap = new HashMap<>();
    
    public void addComponent(FloorComponent component) {
        components.add(component);
        componentMap.put(component.getId(), component);
    }
    
    public void removeComponent(String id) {
        FloorComponent component = componentMap.remove(id);
        if (component != null) {
            components.remove(component);
        }
    }
    
    public FloorComponent getComponent(String id) {
        return componentMap.get(id);
    }
    
    public List<FloorComponent> getComponentsByType(Class<? extends FloorComponent> type) {
        return components.stream()
                .filter(type::isInstance)
                .collect(ArrayList::new, (list, comp) -> list.add(comp), ArrayList::addAll);
    }
    
    public void drawAll(Graphics2D g2d) {
        // Sort components by layer for proper drawing order
        components.sort(Comparator.comparingInt(FloorComponent::getLayer));
        
        for (FloorComponent component : components) {
            component.draw(g2d);
        }
    }
    
    public FloorComponent getComponentAt(int x, int y) {
        // Return the topmost component at the given coordinates
        for (int i = components.size() - 1; i >= 0; i--) {
            FloorComponent component = components.get(i);
            if (component.contains(x, y)) {
                return component;
            }
        }
        return null;
    }
    
    public void updateComponent(String id, FloorComponent newComponent) {
        removeComponent(id);
        addComponent(newComponent);
    }
    
    public void clear() {
        components.clear();
        componentMap.clear();
    }
    
    public int getComponentCount() {
        return components.size();
    }
}

/**
 * Base class for all floor plan components
 */
abstract class FloorComponent {
    protected String id;
    protected int x, y, width, height;
    protected int layer;
    protected boolean visible = true;
    
    public FloorComponent(String id, int x, int y, int width, int height, int layer) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.layer = layer;
    }
    
    public abstract void draw(Graphics2D g2d);
    
    public boolean contains(int px, int py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }
    
    public void setVisible(boolean visible) {
        this.visible = visible;
    }
    
    // Getters
    public String getId() { return id; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getLayer() { return layer; }
    public boolean isVisible() { return visible; }
}

/**
 * Enhanced Parking Slot Component
 */
class EnhancedParkingSlot extends FloorComponent {
    private SlotData slotData;
    private ParkingSlotType type;
    private SlotStatus status;
    private String vehicleNumber;
    private String ticketId;
    private Color currentColor;
    private Color targetColor;
    private javax.swing.Timer animationTimer;
    
    public EnhancedParkingSlot(String id, int x, int y, int width, int height, 
                               SlotData slotData, ParkingSlotType type) {
        super(id, x, y, width, height, 2); // Layer 2 for slots
        this.slotData = slotData;
        this.type = type;
        this.status = SlotStatus.FREE;
        this.currentColor = getStatusColor();
        this.targetColor = currentColor;
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        if (!visible) return;
        
        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillRoundRect(x + 2, y + 2, width, height, 8, 8);
        
        // Draw slot background with gradient
        GradientPaint gradient = new GradientPaint(
            x, y, currentColor,
            x, y + height, currentColor.darker()
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(x, y, width, height, 8, 8);
        
        // Draw border
        g2d.setColor(currentColor.brighter());
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 8, 8);
        
        // Draw slot number
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2d.getFontMetrics();
        String text = slotData.getSlotName();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        int textY = y + (height + fm.getAscent()) / 2;
        g2d.drawString(text, textX, textY);
        
        // Draw type indicator
        drawTypeIndicator(g2d);
        
        // Draw status indicator
        drawStatusIndicator(g2d);
    }
    
    private void drawTypeIndicator(Graphics2D g2d) {
        switch (type) {
            case CHARGING:
                g2d.setColor(Color.CYAN);
                g2d.fillOval(x + width - 15, y + 5, 10, 10);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 8));
                g2d.drawString("⚡", x + width - 13, y + 12);
                break;
            case DISABLED:
                g2d.setColor(Color.MAGENTA);
                g2d.fillRect(x + width - 15, y + 5, 10, 10);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 8));
                g2d.drawString("♿", x + width - 13, y + 12);
                break;
        }
    }
    
    private void drawStatusIndicator(Graphics2D g2d) {
        if (status == SlotStatus.OCCUPIED) {
            // Draw car icon
            g2d.setColor(Color.WHITE);
            g2d.fillRect(x + 5, y + height/2 - 3, 20, 6);
            g2d.fillOval(x + 3, y + height/2 - 1, 4, 4);
            g2d.fillOval(x + 18, y + height/2 - 1, 4, 4);
        }
    }
    
    private Color getStatusColor() {
        switch (status) {
            case OCCUPIED: return new Color(244, 67, 54);
            case RESERVED: return new Color(255, 193, 7);
            case FREE: return new Color(76, 175, 80);
            default: return new Color(158, 158, 158);
        }
    }
    
    public void updateStatus(SlotStatus newStatus) {
        if (newStatus != status) {
            status = newStatus;
            animateColorTransition(getStatusColor());
        }
    }
    
    private void animateColorTransition(Color newColor) {
        targetColor = newColor;
        // Animation logic here
        currentColor = newColor;
    }
    
    public void updateFromSlotData(SlotData slotData) {
        this.slotData = slotData;
        if (slotData.isOccupied()) {
            updateStatus(SlotStatus.OCCUPIED);
        } else if (slotData.isReserved()) {
            updateStatus(SlotStatus.RESERVED);
        } else {
            updateStatus(SlotStatus.FREE);
        }
    }
    
    public SlotStatus getStatus() {
        return status;
    }
}

/**
 * Enhanced Road Path Component
 */
class EnhancedRoadPath extends FloorComponent {
    private RoadType type;
    private Direction direction;
    private Color roadColor;
    private boolean hasMarkings;
    
    public EnhancedRoadPath(String id, int x, int y, int width, int height, 
                           RoadType type, Direction direction) {
        super(id, x, y, width, height, 1); // Layer 1 for roads
        this.type = type;
        this.direction = direction;
        this.roadColor = getRoadColor();
        this.hasMarkings = true;
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        if (!visible) return;
        
        // Draw road shadow
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillRoundRect(x + 1, y + 1, width, height, 8, 8);
        
        // Draw road
        g2d.setColor(roadColor);
        g2d.fillRoundRect(x, y, width, height, 8, 8);
        
        // Draw road markings
        if (hasMarkings) {
            drawRoadMarkings(g2d);
        }
        
        // Draw road border
        g2d.setColor(roadColor.darker());
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(x, y, width, height, 8, 8);
    }
    
    private void drawRoadMarkings(Graphics2D g2d) {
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
    
    public void setHasMarkings(boolean hasMarkings) {
        this.hasMarkings = hasMarkings;
    }
}

/**
 * Enhanced Entry/Exit Point Component
 */
class EnhancedEntryExitPoint extends FloorComponent {
    private String label;
    private boolean isEntry;
    private Color pointColor;
    
    public EnhancedEntryExitPoint(String id, int x, int y, String label, boolean isEntry) {
        super(id, x, y, 60, 40, 3); // Layer 3 for entry/exit points
        this.label = label;
        this.isEntry = isEntry;
        this.pointColor = isEntry ? new Color(76, 175, 80) : new Color(244, 67, 54);
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        if (!visible) return;
        
        // Draw background
        g2d.setColor(pointColor);
        g2d.fillRoundRect(x - 30, y - 20, width, height, 10, 10);
        
        // Draw border
        g2d.setColor(pointColor.darker());
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(x - 30, y - 20, width, height, 10, 10);
        
        // Draw label
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = x - fm.stringWidth(label) / 2;
        int textY = y + fm.getAscent() / 2;
        g2d.drawString(label, textX, textY);
        
        // Draw arrow
        drawArrow(g2d);
    }
    
    private void drawArrow(Graphics2D g2d) {
        g2d.setStroke(new BasicStroke(4));
        g2d.setColor(Color.WHITE);
        
        int[] xPoints = {x - 8, x + 8, x};
        int[] yPoints = {y - 30, y - 30, y - 15};
        
        if (!isEntry) {
            // Reverse arrow for exit
            for (int i = 0; i < yPoints.length; i++) {
                yPoints[i] = y + 15 - (yPoints[i] - y);
            }
        }
        
        g2d.fillPolygon(xPoints, yPoints, 3);
    }
}

/**
 * Enhanced Decorative Element Component
 */
class EnhancedDecorativeElement extends FloorComponent {
    private DecorativeType type;
    private Color elementColor;
    
    public EnhancedDecorativeElement(String id, int x, int y, DecorativeType type) {
        super(id, x, y, 30, 30, 4); // Layer 4 for decorations
        this.type = type;
        this.elementColor = getElementColor();
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        if (!visible) return;
        
        switch (type) {
            case TREE:
                drawTree(g2d);
                break;
            case LIGHTING:
                drawLighting(g2d);
                break;
            case SIGNAGE:
                drawSignage(g2d);
                break;
        }
    }
    
    private void drawTree(Graphics2D g2d) {
        // Draw tree trunk
        g2d.setColor(new Color(139, 69, 19));
        g2d.fillRect(x - 3, y - 10, 6, 20);
        
        // Draw leaves
        g2d.setColor(new Color(34, 139, 34));
        g2d.fillOval(x - 15, y - 25, 30, 30);
        
        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillOval(x - 14, y - 24, 30, 30);
    }
    
    private void drawLighting(Graphics2D g2d) {
        // Draw pole
        g2d.setColor(new Color(105, 105, 105));
        g2d.fillRect(x - 2, y - 20, 4, 20);
        
        // Draw light
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(x - 8, y - 25, 16, 16);
        
        // Draw light glow
        g2d.setColor(new Color(255, 255, 0, 100));
        g2d.fillOval(x - 12, y - 29, 24, 24);
    }
    
    private void drawSignage(Graphics2D g2d) {
        // Draw sign post
        g2d.setColor(new Color(105, 105, 105));
        g2d.fillRect(x - 1, y - 15, 2, 15);
        
        // Draw sign
        g2d.setColor(Color.BLUE);
        g2d.fillRect(x - 8, y - 15, 16, 10);
        
        // Draw sign text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 8));
        g2d.drawString("P", x - 2, y - 6);
    }
    
    private Color getElementColor() {
        switch (type) {
            case TREE: return new Color(34, 139, 34);
            case LIGHTING: return Color.YELLOW;
            case SIGNAGE: return Color.BLUE;
            default: return Color.GRAY;
        }
    }
}

// Enums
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
