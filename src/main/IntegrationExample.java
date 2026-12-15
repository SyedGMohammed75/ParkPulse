/**
 * INTEGRATION EXAMPLE - How to use modern UI components
 * 
 * This file shows examples of integrating modern UI components.
 * Copy the relevant methods into your existing classes.
 */

import javax.swing.*;
import java.awt.*;

public class IntegrationExample {
    
    // =====================================================================
    // EXAMPLE 1: Using ModernSlotPanel with Animation
    // =====================================================================
    
    public void createAnimatedSlotPanelExample() {
        // Create a sample slot data for demonstration
        SlotData sampleSlot = new SlotData(1, 1, 1, "FREE", "STANDARD", 
                                          null, null, null, "PENDING", null, 0.0, 0.0, 0.0);
        
        // Create a modern slot panel
        ModernSlotPanel slotPanel = new ModernSlotPanel(sampleSlot, null);
        
        // Add to your layout
        JPanel gridPanel = new JPanel(new GridLayout(6, 7));
        gridPanel.add(slotPanel);
        
        // Later, when status changes, animate it smoothly:
        // slotPanel.setStatus("OCCUPIED"); // Will animate from green to red
        // slotPanel.setStatus("RESERVED"); // Will animate from red to yellow
    }
    
    // =====================================================================
    // EXAMPLE 2: Using AnimationUtils for Color Transitions
    // =====================================================================
    
    public void animateColorTransitionExample(JButton button) {
        Color fromColor = Color.GREEN;
        Color toColor = Color.RED;
        
        // Animate button color with callback
        AnimationUtils.animateColor(button, fromColor, toColor, 300, () -> {
            System.out.println("Animation complete!");
        });
    }
    
    // =====================================================================
    // EXAMPLE 3: Using ModernDialog for Animated Dialogs
    // =====================================================================
    
    public void showAnimatedDialogExample(Frame parent) {
        // Create modern dialog
        ModernDialog dialog = new ModernDialog(parent, "Add Vehicle");
        
        // Add content using rounded panel
        JPanel content = ModernDialog.createContentPanel();
        content.setLayout(new BorderLayout());
        content.add(new JLabel("Enter Vehicle Details:"), BorderLayout.NORTH);
        
        // Add text fields, buttons, etc.
        JTextField field = new JTextField(20);
        content.add(field, BorderLayout.CENTER);
        
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> dialog.dispose());
        content.add(saveBtn, BorderLayout.SOUTH);
        
        dialog.add(content);
        dialog.pack();
        
        // Show with animation
        dialog.showAnimated(); // Slides in from the right
    }
    
    // =====================================================================
    // EXAMPLE 4: Adding Hover Effects to Buttons
    // =====================================================================
    
    public JButton createModernButton(String text) {
        JButton button = new JButton(text);

        // Styling - Make button always visible
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(150, 40));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        
        // Set default visible colors
        button.setBackground(new Color(240, 240, 240)); // Light gray default
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);

        // Add hover animation using Swing Timer
        final Color originalBg = button.getBackground();
        final Color hoverColor = new Color(70, 130, 180);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                // Animate to hover color
                AnimationUtils.animateColor(button, originalBg, hoverColor, 200, null);
                button.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                // Animate back to original
                AnimationUtils.animateColor(button, hoverColor, originalBg, 200, null);
                button.setForeground(Color.BLACK);
            }
        });

        return button;
    }

    
    // =====================================================================
    // EXAMPLE 5: Creating Animated Status Change
    // =====================================================================
    
    public void animateStatusChange(JPanel statusPanel, Color newColor) {
        // Get current color
        Color currentColor = statusPanel.getBackground();
        
        // Animate transition
        AnimationUtils.animateColor(statusPanel, currentColor, newColor, 300, null);
    }
    
    // =====================================================================
    // EXAMPLE 6: Using Pulse Effect for Important Notifications
    // =====================================================================
    
    public void showPulseNotification(JLabel notificationLabel) {
        // Set notification text
        notificationLabel.setText("⚠️ Payment Required!");
        notificationLabel.setForeground(Color.RED);
        
        // Add pulse effect to draw attention
        AnimationUtils.pulseEffect(notificationLabel);
    }
    
    // =====================================================================
    // EXAMPLE 7: Shake Effect for Error Feedback
    // =====================================================================
    
    public void showErrorFeedback(JTextField textField) {
        textField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        
        // Shake animation
        AnimationUtils.shake(textField, 10, 300);
        
        // Reset after delay
        SwingUtilities.invokeLater(() -> {
            try {
                Thread.sleep(300);
                textField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
    }
    
    // =====================================================================
    // EXAMPLE 8: Creating Gradient Panels
    // =====================================================================
    
    public JPanel createGradientPanel(Color color1, Color color2) {
        return new JPanel() {
            {
                setOpaque(false);
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, color1,
                    0, getHeight(), color2
                );
                
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.dispose();
            }
        };
    }
    
    // =====================================================================
    // COMPLETE INTEGRATION EXAMPLE: Modern Rental Portal Dialog
    // =====================================================================
    
    public void showModernRentalPortal(Frame parent, ParkingSlotDAO dao) {
        // Create modern animated dialog
        ModernDialog dialog = new ModernDialog(parent, "🏠 Rental Portal");
        
        // Create rounded content panel
        JPanel content = ModernDialog.createContentPanel();
        content.setLayout(new BorderLayout(20, 20));
        content.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Header with gradient background
        JPanel header = createGradientPanel(
            new Color(138, 43, 226), // Purple
            new Color(111, 34, 181)
        );
        JLabel headerLabel = new JLabel("🏠 Rental Space Portal");
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(headerLabel);
        
        content.add(header, BorderLayout.NORTH);
        
        // Modern button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton addButton = createModernButton("Add Rental");
        addButton.setBackground(new Color(34, 197, 94)); // Green
        addButton.setForeground(Color.WHITE);
        
        JButton refreshButton = createModernButton("Refresh");
        refreshButton.setBackground(new Color(59, 130, 246)); // Blue
        refreshButton.setForeground(Color.WHITE);
        
        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);
        
        content.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(content);
        dialog.pack();
        dialog.showAnimated(); // Slide in with animation
    }
}

