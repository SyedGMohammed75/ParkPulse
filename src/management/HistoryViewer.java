import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HistoryViewer extends JFrame {
    private final ParkingSlotDAO dao;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField;

    private final Runnable listener = this::loadData;

    public HistoryViewer(ParkingSlotDAO dao) {
        super("History Log");
        this.dao = dao;

        setSize(900, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        // Top: search controls
        JPanel top = new JPanel(new BorderLayout(6,6));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(new JLabel("Search:"));
        searchField = new JTextField(24);
        left.add(searchField);
        top.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSearch = new JButton("Search");
        JButton btnClear  = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");
        right.add(btnSearch);
        right.add(btnClear);
        right.add(btnRefresh);
        top.add(right, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new Object[]{
                "ID","SlotID","Vehicle","Ticket","Action","Timestamp"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Actions
        btnSearch.addActionListener(e -> loadData());
        btnClear.addActionListener(e -> { searchField.setText(""); loadData(); });
        btnRefresh.addActionListener(e -> loadData());

        // initial load and live updates
        loadData();
        AppEvents.addListener(listener);

        // remove listener when window closed
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) {
                AppEvents.removeListener(listener);
            }
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                AppEvents.removeListener(listener);
            }
        });

        setVisible(true);
    }

    private void loadData() {
        String kw = searchField.getText();
        List<String[]> rows = dao.getHistory(kw);
        model.setRowCount(0);
        for (String[] r : rows) {
            // r expected: {id, slotId, vehicleNumber, ticketId, action, timestamp}
            model.addRow(r);
        }
    }
}
