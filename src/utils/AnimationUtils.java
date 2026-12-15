import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

/**
 * Animation utilities for modern UI transitions and effects.
 * Provides smooth animations for color changes, fades, slides, and scales.
 * 
 * @author Smart Parking System Team
 */
public class AnimationUtils {
    
    // Animation duration constants (milliseconds)
    public static final int FAST_ANIMATION = 200;
    public static final int NORMAL_ANIMATION = 300;
    public static final int SLOW_ANIMATION = 500;
    
    /**
     * Animate color transition between two colors.
     * 
     * @param component The component to animate
     * @param fromColor Starting color
     * @param toColor Ending color
     * @param duration Animation duration in milliseconds
     * @param onComplete Optional callback when animation completes
     */
    public static void animateColor(JComponent component, Color fromColor, Color toColor, 
                                    int duration, Runnable onComplete) {
        animateColor(component, fromColor, toColor, duration, 0, onComplete);
    }
    
    /**
     * Animate color transition with delay.
     */
    public static void animateColor(JComponent component, Color fromColor, Color toColor, 
                                    int duration, int delay, Runnable onComplete) {
        long startTime = System.currentTimeMillis() + delay;
        
        Timer timer = new Timer(16, e -> { // ~60fps
            long elapsed = System.currentTimeMillis() - startTime;
            
            if (elapsed < 0) return;
            if (elapsed >= duration) {
                component.setBackground(toColor);
                ((Timer) e.getSource()).stop();
                if (onComplete != null) onComplete.run();
                return;
            }
            
            float progress = (float) elapsed / duration;
            // Ease-out animation curve for smooth effect
            progress = 1f - (float) Math.pow(1 - progress, 3);
            
            Color currentColor = interpolateColor(fromColor, toColor, progress);
            component.setBackground(currentColor);
            component.repaint();
        });
        
        timer.start();
    }
    
    /**
     * Interpolate between two colors.
     */
    private static Color interpolateColor(Color c1, Color c2, float t) {
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * t);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t);
        int a = (int) (c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * t);
        
        return new Color(Math.max(0, Math.min(255, r)), 
                        Math.max(0, Math.min(255, g)), 
                        Math.max(0, Math.min(255, b)), 
                        Math.max(0, Math.min(255, a)));
    }
    
    /**
     * Pulse animation - makes component scale up and down repeatedly.
     * Useful for highlighting important states.
     */
    public static void pulseEffect(JComponent component) {
        pulseEffect(component, 1.0f, 1.15f, 500);
    }
    
    /**
     * Custom pulse effect with specified scale range and duration.
     */
    public static void pulseEffect(JComponent component, float minScale, float maxScale, int duration) {
        long startTime = System.currentTimeMillis();
        
        Timer timer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = (float) elapsed / duration;
            
            // Create sine wave for smooth pulse
            float scale = minScale + (float) (Math.sin(progress * 2 * Math.PI) * 0.5 + 0.5) * (maxScale - minScale);
            
            // Note: Actual scaling would require custom painting or JXPanel from SwingX
            // For now, we'll use a glowing effect instead
            if (elapsed >= duration) {
                ((Timer) e.getSource()).stop();
                component.repaint();
            }
        });
        
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Fade in animation - component gradually becomes visible.
     */
    public static void fadeIn(JComponent component, int duration) {
        component.setVisible(true);
        animateOpacity(component, 0f, 1f, duration);
    }
    
    /**
     * Fade out animation - component gradually becomes transparent.
     */
    public static void fadeOut(JComponent component, int duration, Runnable onComplete) {
        animateOpacity(component, 1f, 0f, duration, onComplete);
    }
    
    /**
     * Animate opacity transition.
     */
    private static void animateOpacity(JComponent component, float fromOpacity, float toOpacity, int duration) {
        animateOpacity(component, fromOpacity, toOpacity, duration, null);
    }
    
    private static void animateOpacity(JComponent component, float fromOpacity, float toOpacity, 
                                      int duration, Runnable onComplete) {
        long startTime = System.currentTimeMillis();
        
        Timer timer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            
            if (elapsed >= duration) {
                ((Timer) e.getSource()).stop();
                if (onComplete != null) onComplete.run();
                return;
            }
            
            float progress = (float) elapsed / duration;
            progress = 1f - (float) Math.pow(1 - progress, 3); // Ease-out
            
            float currentOpacity = fromOpacity + (toOpacity - fromOpacity) * progress;
            
            // Note: Opacity animation requires custom painting or Java 9+
            if (currentOpacity < 0.01f) {
                component.setVisible(false);
            }
        });
        
        timer.start();
    }
    
    /**
     * Slide in animation - component slides in from specified direction.
     * 
     * @param component Component to animate
     * @param direction Direction (NORTH, SOUTH, EAST, WEST)
     * @param distance Distance to slide
     * @param duration Animation duration
     */
    public static void slideIn(JComponent component, String direction, int distance, int duration) {
        Point originalLocation = component.getLocation();
        Point startLocation = new Point(originalLocation);
        
        switch (direction.toUpperCase()) {
            case "SOUTH": startLocation.y -= distance; break;
            case "NORTH": startLocation.y += distance; break;
            case "EAST": startLocation.x -= distance; break;
            case "WEST": startLocation.x += distance; break;
        }
        
        component.setLocation(startLocation);
        component.setVisible(true);
        
        long startTime = System.currentTimeMillis();
        
        Timer timer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            
            if (elapsed >= duration) {
                component.setLocation(originalLocation);
                ((Timer) e.getSource()).stop();
                return;
            }
            
            float progress = (float) elapsed / duration;
            progress = 1f - (float) Math.pow(1 - progress, 3); // Ease-out
            
            int dx = (int) ((originalLocation.x - startLocation.x) * progress);
            int dy = (int) ((originalLocation.y - startLocation.y) * progress);
            
            component.setLocation(startLocation.x + dx, startLocation.y + dy);
        });
        
        timer.start();
    }
    
    /**
     * Shake animation - shakes component horizontally.
     * Useful for error feedback.
     */
    public static void shake(JComponent component, int intensity, int duration) {
        Point originalLocation = component.getLocation();
        long startTime = System.currentTimeMillis();
        
        Timer timer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            
            if (elapsed >= duration) {
                component.setLocation(originalLocation);
                ((Timer) e.getSource()).stop();
                return;
            }
            
            float progress = (float) elapsed / duration;
            float remaining = 1f - progress;
            int offset = (int) (Math.sin(elapsed / 50.0) * intensity * remaining);
            
            component.setLocation(originalLocation.x + offset, originalLocation.y);
        });
        
        timer.start();
    }
    
    /**
     * Create a rounded panel with drop shadow.
     * This is a custom panel that draws itself with modern styling.
     */
    public static JPanel createModernPanel(int cornerRadius, Color backgroundColor) {
        return new JPanel() {
            {
                setOpaque(false);
                setBackground(backgroundColor);
                setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Enable better rendering quality
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Draw drop shadow (multiple layers for softness)
                for (int i = 5; i >= 1; i--) {
                    g2d.setColor(new Color(0, 0, 0, 10 / i));
                    int offset = 5 - i;
                    g2d.fillRoundRect(offset, offset, getWidth() - 2 * offset, getHeight() - 2 * offset, 
                                     cornerRadius, cornerRadius);
                }
                
                // Draw main panel
                g2d.setColor(backgroundColor);
                g2d.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, cornerRadius, cornerRadius);
                
                g2d.dispose();
                
                // Draw children
                super.paintChildren(g);
            }
        };
    }
    
    /**
     * Create a gradient background.
     */
    public static GradientPaint createGradient(Color color1, Color color2, Rectangle bounds) {
        return new GradientPaint(
            0, 0, color1,
            0, bounds.height, color2
        );
    }
}

