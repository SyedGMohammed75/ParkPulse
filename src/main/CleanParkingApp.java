import javax.swing.*;
import java.awt.*;

/**
 * Clean, Simple, and Highly Interactive Parking System
 * Features: Uncluttered design, big touch-friendly buttons, clear interactions
 */
public class CleanParkingApp extends JFrame {
    private final ParkingSlotDAO dao;
    private CleanParkingGrid parkingGrid;
    private CleanFloorSelector floorSelector;
    private JScrollPane gridScroll;
    private int currentFloor = 1;
    private final JLabel statusLabel = new JLabel(" ");
    
    private final Runnable statusUpdater = this::updateStatus;

    public CleanParkingApp() {
        dao = new ParkingSlotDAO();
        
        setupWindow();
        createMenuBar();
        createFloorSelector();
        createParkingGrid();
        createStatusBar();
        
        updateStatus();
        AppEvents.addListener(statusUpdater);
        
        setVisible(true);
    }
    
    private void setupWindow() {
        setTitle("Smart Parking System - Clean & Interactive");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File Menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        // View Menu
        JMenu viewMenu = new JMenu("View");
        
        JMenuItem dbViewerItem = new JMenuItem("Database Viewer");
        dbViewerItem.addActionListener(e -> new DatabaseViewer(dao));
        viewMenu.add(dbViewerItem);
        
        JMenuItem historyItem = new JMenuItem("History Log");
        historyItem.addActionListener(e -> new HistoryViewer(dao));
        viewMenu.add(historyItem);
        
        JMenuItem floorStatusItem = new JMenuItem("Floor Status");
        floorStatusItem.addActionListener(e -> showFloorStatus());
        viewMenu.add(floorStatusItem);
        
        JMenuItem rentalPortalItem = new JMenuItem("Rental Portal");
        rentalPortalItem.addActionListener(e -> RentalPortalDialog.showRentalPortal(this, dao));
        viewMenu.add(rentalPortalItem);
        
        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem legendItem = new JMenuItem("Legend");
        legendItem.addActionListener(e -> showLegend());
        helpMenu.add(legendItem);
        
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createFloorSelector() {
        floorSelector = new CleanFloorSelector(currentFloor, this::switchFloor);
        add(floorSelector, BorderLayout.NORTH);
    }
    
    private void createParkingGrid() {
        parkingGrid = new CleanParkingGrid(dao, currentFloor);
        gridScroll = new JScrollPane(parkingGrid);
        gridScroll.setBorder(null);
        gridScroll.getViewport().setBackground(new Color(248, 250, 252));
        add(gridScroll, BorderLayout.CENTER);
    }
    
    private void createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(248, 250, 252));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(51, 65, 85));
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        // Add quick stats
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setOpaque(false);
        
        JLabel quickStats = new JLabel();
        quickStats.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        quickStats.setForeground(new Color(107, 114, 128));
        updateQuickStats(quickStats);
        statsPanel.add(quickStats);
        
        statusBar.add(statsPanel, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);
    }
    
    private void switchFloor(int floor) {
        currentFloor = floor;
        
        // Update floor selector
        remove(floorSelector);
        floorSelector = new CleanFloorSelector(currentFloor, this::switchFloor);
        add(floorSelector, BorderLayout.NORTH);
        
        // Update parking grid
        remove(gridScroll);
        parkingGrid = new CleanParkingGrid(dao, floor);
        gridScroll = new JScrollPane(parkingGrid);
        gridScroll.setBorder(null);
        gridScroll.getViewport().setBackground(new Color(248, 250, 252));
        add(gridScroll, BorderLayout.CENTER);
        
        revalidate();
        repaint();
        updateStatus();
    }
    
    private void updateStatus() {
        int f = currentFloor;
        int rentalCount = dao.getRentalSpaces().size();
        statusLabel.setText("Floor " + f + " — Free: " + dao.countFree(f) +
                " | Occupied: " + dao.countOccupied(f) +
                " | Reserved: " + dao.countReserved(f) +
                " | Rentals: " + rentalCount);
    }
    
    private void updateQuickStats(JLabel statsLabel) {
        int totalSlots = dao.countFree(currentFloor) + dao.countOccupied(currentFloor) + dao.countReserved(currentFloor);
        int occupiedSlots = dao.countOccupied(currentFloor);
        double occupancyRate = totalSlots > 0 ? (double) occupiedSlots / totalSlots * 100 : 0;
        
        statsLabel.setText(String.format("Total: %d | Occupancy: %.1f%%", totalSlots, occupancyRate));
    }
    
    private void showFloorStatus() {
        int f = currentFloor;
        int free = dao.countFree(f);
        int occupied = dao.countOccupied(f);
        int reserved = dao.countReserved(f);
        int total = free + occupied + reserved;
        double occupancyRate = total > 0 ? (double) occupied / total * 100 : 0;
        
        String status = String.format(
            "<html><div style='text-align: center;'>" +
            "<h3>Floor %d Status</h3>" +
            "<table style='margin: 0 auto;'>" +
            "<tr><td><b>Free:</b></td><td style='color: #4CAF50;'>%d</td></tr>" +
            "<tr><td><b>Occupied:</b></td><td style='color: #F44336;'>%d</td></tr>" +
            "<tr><td><b>Reserved:</b></td><td style='color: #FFC107;'>%d</td></tr>" +
            "<tr><td><b>Total:</b></td><td>%d</td></tr>" +
            "<tr><td><b>Occupancy Rate:</b></td><td>%.1f%%</td></tr>" +
            "</table></div></html>",
            f, free, occupied, reserved, total, occupancyRate
        );
        
        JLabel statusLabel = new JLabel(status);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JOptionPane.showMessageDialog(this, statusLabel, "Floor Status", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showLegend() {
        String legend = "<html><div style='text-align: center;'>" +
            "<h3>Parking Slot Legend</h3>" +
            "<table style='margin: 0 auto; text-align: left;'>" +
            "<tr><td style='color: #4CAF50; font-size: 20px;'>●</td><td>Available</td></tr>" +
            "<tr><td style='color: #F44336; font-size: 20px;'>●</td><td>Occupied</td></tr>" +
            "<tr><td style='color: #FFC107; font-size: 20px;'>●</td><td>Reserved</td></tr>" +
            "<tr><td style='color: #2196F3; font-size: 20px;'>●</td><td>Charging Station</td></tr>" +
            "<tr><td style='color: #9C27B0; font-size: 20px;'>●</td><td>Disabled Parking</td></tr>" +
            "</table>" +
            "<br><b>Interactions:</b><br>" +
            "• Click slot for actions<br>" +
            "• Right-click for context menu<br>" +
            "• Hover for details<br>" +
            "• Use keyboard shortcuts</div></html>";
        
        JLabel legendLabel = new JLabel(legend);
        legendLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JOptionPane.showMessageDialog(this, legendLabel, "Parking Legend", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        String about = "<html><div style='text-align: center;'>" +
            "<h2>Smart Parking System</h2>" +
            "<p><b>Clean & Interactive Design</b></p>" +
            "<p>Modern, touch-friendly interface with:</p>" +
            "<ul style='text-align: left; display: inline-block;'>" +
            "<li>Big, clickable parking slots</li>" +
            "<li>Clear visual feedback</li>" +
            "<li>Context menus and tooltips</li>" +
            "<li>Uncluttered layout</li>" +
            "<li>Smooth interactions</li>" +
            "</ul>" +
            "<br><b>Developed by:</b><br>" +
            "Aryav Pandey, Snehal Haldar,<br>" +
            "Anuj Kumar, Syed Gaffar</div></html>";
        
        JLabel aboutLabel = new JLabel(about);
        aboutLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JOptionPane.showMessageDialog(this, aboutLabel, "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Customize UI properties for modern look
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("ProgressBar.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            
            System.out.println("✓ Modern Look and Feel Applied");
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            try {
                new CleanParkingApp();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Error starting application: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
