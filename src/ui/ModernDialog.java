import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Modern animated dialog with slide-in and fade effects.
 * Wraps any JDialog to add smooth entrance animations.
 * 
 * Usage:
 *   ModernDialog dialog = new ModernDialog(parent, "Title");
 *   dialog.add(content);
 *   dialog.pack();
 *   dialog.showAnimated();
 */
public class ModernDialog extends JDialog {
    
    private boolean isAnimating = false;
    
    public ModernDialog(Frame parent, String title) {
        super(parent, title, true);
        setUndecorated(true);
        
        // Add window close listener
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                hideAnimated(() -> dispose());
            }
        });
    }
    
    /**
     * Show dialog with fade + slide animation.
     */
    public void showAnimated() {
        showAnimated("EAST", 300);
    }
    
    /**
     * Show dialog with custom animation.
     */
    public void showAnimated(String slideDirection, int duration) {
        if (isAnimating) return;
        isAnimating = true;
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension dialogSize = getSize();
        
        Point startPos = calculateStartPosition(slideDirection, screenSize, dialogSize);
        Point endPos = new Point(
            (screenSize.width - dialogSize.width) / 2,
            (screenSize.height - dialogSize.height) / 2
        );
        
        setOpacity(0f);
        setLocation(startPos);
        setVisible(true);
        
        long startTime = System.currentTimeMillis();
        
        Timer timer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            
            if (elapsed >= duration) {
                setLocation(endPos);
                setOpacity(1f);
                ((Timer) e.getSource()).stop();
                isAnimating = false;
                return;
            }
            
            float progress = (float) elapsed / duration;
            // Ease-out for smooth deceleration
            progress = 1f - (float) Math.pow(1 - progress, 3);
            
            // Interpolate position
            int x = (int) (startPos.x + (endPos.x - startPos.x) * progress);
            int y = (int) (startPos.y + (endPos.y - startPos.y) * progress);
            setLocation(x, y);
            
            // Interpolate opacity
            setOpacity(progress);
            repaint();
        });
        
        timer.start();
    }
    
    /**
     * Hide dialog with fade animation.
     */
    public void hideAnimated(Runnable onComplete) {
        if (isAnimating) {
            if (onComplete != null) onComplete.run();
            return;
        }
        
        isAnimating = true;
        float startOpacity = getOpacity();
        long startTime = System.currentTimeMillis();
        int duration = 200;
        
        Timer timer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            
            if (elapsed >= duration) {
                ((Timer) e.getSource()).stop();
                isAnimating = false;
                if (onComplete != null) onComplete.run();
                return;
            }
            
            float progress = (float) elapsed / duration;
            setOpacity(startOpacity * (1 - progress));
            repaint();
        });
        
        timer.start();
    }
    
    /**
     * Calculate starting position for slide animation.
     */
    private Point calculateStartPosition(String direction, Dimension screenSize, Dimension dialogSize) {
        int centerX = (screenSize.width - dialogSize.width) / 2;
        int centerY = (screenSize.height - dialogSize.height) / 2;
        
        switch (direction.toUpperCase()) {
            case "EAST":
                return new Point(screenSize.width, centerY);
            case "WEST":
                return new Point(-dialogSize.width, centerY);
            case "SOUTH":
                return new Point(centerX, screenSize.height);
            case "NORTH":
                return new Point(centerX, -dialogSize.height);
            default:
                return new Point(centerX, centerY);
        }
    }
    
    /**
     * Create a modern rounded content panel.
     */
    public static JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setOpaque(false);
        
        return new JPanel() {
            {
                setOpaque(false);
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int cornerRadius = 20;
                
                // Draw panel background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
                
                // Draw border
                g2d.setColor(new Color(230, 230, 230));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
                
                g2d.dispose();
            }
        };
    }
}

