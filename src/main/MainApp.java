import javax.swing.*;
import java.awt.*;

public class MainApp extends JFrame {
    private final ParkingSlotDAO dao;
    private SmartParkingFloor grid;
    private JScrollPane gridScroll;
    private int currentFloor = 1;
    private final JLabel statusLabel = new JLabel(" ");

    private final Runnable statusUpdater = this::updateStatus;

    public MainApp() {
        dao = new ParkingSlotDAO();

        setTitle("ParkPulse — Smart Parking System");
        setSize(1100, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(buildMenuBar());

        // Floor buttons
        JPanel floors = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton[] floorButtons = new JButton[4];
        for (int i = 1; i <= 4; i++) {
            int f = i;
            JButton btn = new JButton("Floor " + i);
            btn.setFocusPainted(false);
            floorButtons[i - 1] = btn;
            btn.addActionListener(e -> {
                switchFloor(f);
                updateFloorButtons(floorButtons);
            });
            floors.add(btn);
        }
        updateFloorButtons(floorButtons);
        add(floors, BorderLayout.NORTH);

        // Initial smart parking floor with roads and responsive buttons
        grid = new SmartParkingFloor(dao, currentFloor);
        gridScroll = new JScrollPane(grid);
        add(gridScroll, BorderLayout.CENTER);

        // Status bar (live)
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        statusBar.add(statusLabel, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);
        updateStatus();

        AppEvents.addListener(statusUpdater);

        setVisible(true);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        // File
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        file.add(exit);

        // View
        JMenu view = new JMenu("View");
        JMenuItem db = new JMenuItem("Database Viewer");
        db.addActionListener(e -> new DatabaseViewer(dao));
        view.add(db);

        JMenuItem hist = new JMenuItem("History Log");
        hist.addActionListener(e -> new HistoryViewer(dao));
        view.add(hist);

        JMenuItem floorStatus = new JMenuItem("Floor Status");
        floorStatus.addActionListener(e -> showFloorStatus());
        view.add(floorStatus);
        
        JMenuItem rentalPortal = new JMenuItem("Rental Portal");
        rentalPortal.addActionListener(e -> RentalPortalDialog.showRentalPortal(this, dao));
        view.add(rentalPortal);

        // Help
        JMenu help = new JMenu("Help");
        JMenuItem legend = new JMenuItem("Info");
        legend.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "🎯 CLEAN & INTERACTIVE PARKING SYSTEM\n\n" +
                "🟢 Green = Available Parking\n🔴 Red = Occupied\n🟡 Yellow = Reserved\n" +
                "🔵 Blue = Charging Station\n🟣 Purple = Disabled Parking\n\n" +
                "🖱️ INTERACTIONS:\n" +
                "• Click any slot for actions\n" +
                "• Right-click for context menu\n" +
                "• Hover for detailed tooltips\n" +
                "• Big, touch-friendly buttons\n" +
                "• Clear visual feedback\n\n" +
                "✨ Clean, uncluttered design with smooth interactions!",
                "Clean Parking System Legend", JOptionPane.INFORMATION_MESSAGE));
        help.add(legend);

        // About
        JMenu about = new JMenu("About");
        JMenuItem ab = new JMenuItem("About");
        ab.addActionListener(e -> {
            JLabel lbl = new JLabel(
                "<html><center>" +
                "<div style='font-size:18px; font-weight:bold; margin-bottom:6px;'>ParkPulse</div>" +
                "<div style='font-size:12px; color:#555;'>Smart Parking System</div>" +
                "<div style='margin-top:8px;'>Developed by:</div>" +
                "<div style='font-size:14px; font-weight:bold; margin-top:6px;'>" +
                "Aryav Pandey<br>Snehal Haldar<br>Anuj Kumar<br>Syed Gaffar" +
                "</div></center></html>"
            );
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            JOptionPane.showMessageDialog(this, lbl, "About", JOptionPane.PLAIN_MESSAGE);
        });
        about.add(ab);

        bar.add(file);
        bar.add(view);
        bar.add(help);
        bar.add(about);
        return bar;
    }

    private void showFloorStatus() {
        int f = currentFloor;
        int free = dao.countFree(f);
        int occ  = dao.countOccupied(f);
        int res  = dao.countReserved(f);
        JOptionPane.showMessageDialog(this,
                "Floor " + f + " Status\n"
                        + "Free: " + free + "\n"
                        + "Occupied: " + occ + "\n"
                        + "Reserved: " + res,
                "Floor Status",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateFloorButtons(JButton[] floorButtons) {
        for (int i = 0; i < floorButtons.length; i++) {
            boolean active = (i + 1) == currentFloor;
            JButton btn = floorButtons[i];
            btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
            if (active) {
                btn.setBackground(new Color(59, 130, 246));
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(null);
                btn.setForeground(null);
            }
        }
    }

    private void switchFloor(int floor) {
        currentFloor = floor;
        remove(gridScroll);
        grid = new SmartParkingFloor(dao, floor);
        gridScroll = new JScrollPane(grid);
        gridScroll.getVerticalScrollBar().setUnitIncrement(16);
        gridScroll.getHorizontalScrollBar().setUnitIncrement(16);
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

    public static void main(String[] args) {
        // Initialize FlatLaf for modern look and feel
        try {
            // Try to use FlatLaf (requires flatlaf-x.x.x.jar in classpath)
            Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLaf");
            java.lang.reflect.Method method = flatLafClass.getMethod("setup");
            method.invoke(null);
            
            // Set modern theme
            System.setProperty("flatlaf.uiScale", "1.0");
            
            // Customize FlatLaf colors
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            
            System.out.println("✓ FlatLaf Modern Theme Applied");
        } catch (ClassNotFoundException e) {
            // FlatLaf not found - use system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                System.out.println("✓ System Look and Feel Applied");
            } catch (Exception ex) {
                System.err.println("Could not set look and feel");
            }
        } catch (Exception e) {
            // Fallback to system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("Could not set look and feel");
            }
        }
        
        SwingUtilities.invokeLater(MainApp::new);
    }
}
