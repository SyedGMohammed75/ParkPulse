import java.awt.GraphicsEnvironment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;

public class ParkingSlotDAO {
    private Connection conn;
    // In-memory fallback when JDBC driver is missing
    private final List<SlotData> memorySlots = new ArrayList<>();
    private final List<String[]> memoryHistory = new ArrayList<>();
    private boolean inMemory = false;
    private int nextId = 1;

    public ParkingSlotDAO() {
        try {
            conn = DatabaseManager.getConnection();
            if (conn == null) {
                // Switch to in-memory fallback and populate default slots
                inMemory = true;
                initializeMemorySlots();
                if (!GraphicsEnvironment.isHeadless()) {
                    try {
                        JOptionPane.showMessageDialog(null,
                                "Running with in-memory database (no sqlite-jdbc found). Data will not be persisted.",
                                "In-Memory Fallback", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ignored) {}
                } else {
                    System.err.println("Running with in-memory database (no sqlite-jdbc found). Data will not be persisted.");
                }
            } else {
                initializeSchema();
                ensureSlotsPresent();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeMemorySlots() {
        memorySlots.clear();
        for (int f = 1; f <= 4; f++) {
            for (int n = 1; n <= 42; n++) {
                String slotType = isCornerSlot(n) ? "CHARGING" : "NORMAL";
                SlotData s = new SlotData(nextId++, f, n, "FREE", slotType, null, null, null, "PENDING", null, 0.0, 0.0, 0.0);
                memorySlots.add(s);
            }
        }
    }

    private void initializeSchema() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS parking_slots (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "floor INTEGER NOT NULL," +
                    "slotNumber INTEGER NOT NULL," +
                    "status TEXT NOT NULL," +           // FREE | OCCUPIED | RESERVED | RENTAL
                    "slotType TEXT NOT NULL DEFAULT 'NORMAL'," + // NORMAL | CHARGING | RENTAL
                    "reserver TEXT," +
                    "vehicleNumber TEXT," +
                    "ticketId TEXT," +
                    "paymentStatus TEXT DEFAULT 'PENDING'," + // PENDING | PAID | LATER
                    "rentalOwner TEXT," + // For rental spaces
                    "rentalPrice REAL DEFAULT 0.0," +
                    "latitude REAL DEFAULT 0.0," + // GPS latitude
                    "longitude REAL DEFAULT 0.0)"); // GPS longitude
            st.execute("CREATE INDEX IF NOT EXISTS idx_floor ON parking_slots(floor)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_status ON parking_slots(status)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_slot_type ON parking_slots(slotType)");
            
            // Add location columns if they don't exist (for existing databases)
            addColumnIfNotExists("parking_slots", "latitude", "REAL DEFAULT 0.0");
            addColumnIfNotExists("parking_slots", "longitude", "REAL DEFAULT 0.0");
        }
        // History log
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS history_log (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "slotId INTEGER," +
                    "vehicleNumber TEXT," +
                    "ticketId TEXT," +
                    "action TEXT," + // ENTRY, EXIT, RESERVE, RELEASE
                    "timestamp TEXT DEFAULT (datetime('now')))");
            st.execute("CREATE INDEX IF NOT EXISTS idx_hist_time ON history_log(timestamp)");
        }
    }

    private void ensureSlotsPresent() throws SQLException {
        int count = 0;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM parking_slots")) {
            if (rs.next()) count = rs.getInt(1);
        }
        if (count == 0) {
            String ins = "INSERT INTO parking_slots(floor, slotNumber, status, slotType, reserver, vehicleNumber, ticketId, paymentStatus, rentalOwner, rentalPrice) " +
                         "VALUES(?, ?, 'FREE', ?, NULL, NULL, NULL, 'PENDING', NULL, 0.0)";
            try (PreparedStatement ps = conn.prepareStatement(ins)) {
                for (int f = 1; f <= 4; f++) {
                    for (int n = 1; n <= 42; n++) {
                        ps.setInt(1, f);
                        ps.setInt(2, n);
                        
                        // Determine slot type based on position (corners are charging points)
                        String slotType = "NORMAL";
                        if (isCornerSlot(n)) {
                            slotType = "CHARGING";
                        }
                        
                        ps.setString(3, slotType);
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }
        }
    }
    
    private boolean isCornerSlot(int slotNumber) {
        // 6x7 grid layout - corners are positions 1, 7, 36, 42
        return slotNumber == 1 || slotNumber == 7 || slotNumber == 36 || slotNumber == 42;
    }
    
    private void addColumnIfNotExists(String tableName, String columnName, String columnDef) {
        try (Statement st = conn.createStatement()) {
            // Check if column exists
            try (ResultSet rs = st.executeQuery("PRAGMA table_info(" + tableName + ")")) {
                boolean columnExists = false;
                while (rs.next()) {
                    if (columnName.equals(rs.getString("name"))) {
                        columnExists = true;
                        break;
                    }
                }
                if (!columnExists) {
                    st.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDef);
                }
            }
        } catch (SQLException e) {
            // Column might already exist, ignore error
            System.out.println("Note: Column " + columnName + " already exists or could not be added.");
        }
    }

    private SlotData fromRow(ResultSet rs) throws SQLException {
        return new SlotData(
                rs.getInt("id"),
                rs.getInt("floor"),
                rs.getInt("slotNumber"),
                rs.getString("status"),
                rs.getString("slotType"),
                rs.getString("reserver"),
                rs.getString("vehicleNumber"),
                rs.getString("ticketId"),
                rs.getString("paymentStatus"),
                rs.getString("rentalOwner"),
                rs.getDouble("rentalPrice"),
                rs.getDouble("latitude"),
                rs.getDouble("longitude")
        );
    }

    public synchronized List<SlotData> getAllSlots() {
        if (inMemory) {
            return new ArrayList<>(memorySlots);
        }
        List<SlotData> list = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots ORDER BY floor, slotNumber";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(fromRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public synchronized List<SlotData> getSlotsForFloor(int floor) {
        if (inMemory) {
            List<SlotData> out = new ArrayList<>();
            for (SlotData s : memorySlots) if (s.getFloor() == floor) out.add(s);
            out.sort((a,b) -> Integer.compare(a.getSlotNumber(), b.getSlotNumber()));
            return out;
        }
        List<SlotData> list = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots WHERE floor=? ORDER BY slotNumber";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, floor);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(fromRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // -------- Actions + History --------
    public synchronized void assignVehicle(int slotId, String vehicleNumber, String ticketId) {
        if (inMemory) {
            for (SlotData s : memorySlots) {
                if (s.getSlotId() == slotId) {
                    s.setStatus("OCCUPIED");
                    s.setReserver(null);
                    s.setVehicleNumber(vehicleNumber);
                    s.setTicketId(ticketId);
                    logHistory(slotId, vehicleNumber, ticketId, "ENTRY");
                    AppEvents.fireDataChanged();
                    return;
                }
            }
            return;
        }
        String sql = "UPDATE parking_slots SET status='OCCUPIED', reserver=NULL, vehicleNumber=?, ticketId=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicleNumber);
            ps.setString(2, ticketId);
            ps.setInt(3, slotId);
            ps.executeUpdate();
            logHistory(slotId, vehicleNumber, ticketId, "ENTRY");
            AppEvents.fireDataChanged();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public synchronized boolean releaseVehicle(int slotId, String ticketId) {
        if (inMemory) {
            for (SlotData s : memorySlots) {
                if (s.getSlotId() == slotId) {
                    String currentTicket = s.getTicketId();
                    String vehicle = s.getVehicleNumber();
                    if (currentTicket != null && currentTicket.equals(ticketId)) {
                        s.setStatus("FREE");
                        s.setVehicleNumber(null);
                        s.setTicketId(null);
                        logHistory(slotId, vehicle, ticketId, "EXIT");
                        AppEvents.fireDataChanged();
                        return true;
                    }
                }
            }
            return false;
        }
        String check = "SELECT vehicleNumber, ticketId FROM parking_slots WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(check)) {
            ps.setInt(1, slotId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String currentTicket = rs.getString("ticketId");
                String vehicle = rs.getString("vehicleNumber");
                if (currentTicket != null && currentTicket.equals(ticketId)) {
                    try (PreparedStatement ps2 = conn.prepareStatement(
                            "UPDATE parking_slots SET status='FREE', vehicleNumber=NULL, ticketId=NULL WHERE id=?")) {
                        ps2.setInt(1, slotId);
                        ps2.executeUpdate();
                    }
                    logHistory(slotId, vehicle, ticketId, "EXIT");
                    AppEvents.fireDataChanged();
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public synchronized void reserveSlot(int slotId, String reserver) {
        if (inMemory) {
            for (SlotData s : memorySlots) {
                if (s.getSlotId() == slotId) {
                    s.setStatus("RESERVED");
                    s.setReserver(reserver);
                    s.setVehicleNumber(null);
                    s.setTicketId(null);
                    logHistory(slotId, null, null, "RESERVE");
                    AppEvents.fireDataChanged();
                    return;
                }
            }
            return;
        }
        String sql = "UPDATE parking_slots SET status='RESERVED', reserver=?, vehicleNumber=NULL, ticketId=NULL WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reserver);
            ps.setInt(2, slotId);
            ps.executeUpdate();
            logHistory(slotId, null, null, "RESERVE");
            AppEvents.fireDataChanged();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public synchronized void releaseReservation(int slotId) {
        if (inMemory) {
            for (SlotData s : memorySlots) {
                if (s.getSlotId() == slotId) {
                    s.setStatus("FREE");
                    s.setReserver(null);
                    logHistory(slotId, null, null, "RELEASE");
                    AppEvents.fireDataChanged();
                    return;
                }
            }
            return;
        }
        String sql = "UPDATE parking_slots SET status='FREE', reserver=NULL WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            ps.executeUpdate();
            logHistory(slotId, null, null, "RELEASE");
            AppEvents.fireDataChanged();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public synchronized SlotData getSlot(int slotId) {
        if (inMemory) {
            for (SlotData s : memorySlots) if (s.getSlotId() == slotId) return s;
            return null;
        }
        String sql = "SELECT * FROM parking_slots WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return fromRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // -------- Counts --------
    public synchronized int countOccupied(int floor) { return countByStatus(floor, "OCCUPIED"); }
    public synchronized int countReserved(int floor) { return countByStatus(floor, "RESERVED"); }
    public synchronized int countFree(int floor)     { return countByStatus(floor, "FREE"); }

    private int countByStatus(int floor, String status) {
        if (inMemory) {
            int c = 0;
            for (SlotData s : memorySlots) if (s.getFloor() == floor && status.equals(s.getStatus())) c++;
            return c;
        }
        String sql = "SELECT COUNT(*) FROM parking_slots WHERE floor=? AND status=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, floor);
            ps.setString(2, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // -------- Search --------
    public synchronized List<SlotData> searchSlots(String keyword) {
        List<SlotData> list = new ArrayList<>();
        if (keyword == null) keyword = "";
        String low = keyword.toLowerCase();
        if (inMemory) {
            for (SlotData s : memorySlots) {
                String composite = ("F" + s.getFloor() + "P" + s.getSlotNumber()).toLowerCase();
                if (composite.contains(low) || (s.getVehicleNumber() != null && s.getVehicleNumber().toLowerCase().contains(low))
                        || (s.getTicketId() != null && s.getTicketId().toLowerCase().contains(low))
                        || (s.getReserver() != null && s.getReserver().toLowerCase().contains(low))) {
                    list.add(s);
                }
            }
            list.sort((a,b) -> {
                int f = Integer.compare(a.getFloor(), b.getFloor());
                return f != 0 ? f : Integer.compare(a.getSlotNumber(), b.getSlotNumber());
            });
            return list;
        }
        String like = "%" + keyword + "%";
        String sql =
            "SELECT * FROM parking_slots WHERE " +
            " (('F' || floor || 'P' || slotNumber) LIKE ? " +
            " OR IFNULL(vehicleNumber,'') LIKE ? " +
            " OR IFNULL(ticketId,'') LIKE ? " +
            " OR IFNULL(reserver,'') LIKE ?) " +
            " ORDER BY floor, slotNumber";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(fromRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // -------- History DAO --------
    public synchronized void logHistory(int slotId, String vehicleNumber, String ticketId, String action) {
        if (inMemory) {
            String ts = java.time.LocalDateTime.now().toString();
            memoryHistory.add(new String[]{String.valueOf(slotId), vehicleNumber == null ? "" : vehicleNumber,
                    ticketId == null ? "" : ticketId, action, ts});
            return;
        }
        String sql = "INSERT INTO history_log(slotId, vehicleNumber, ticketId, action, timestamp) " +
                     "VALUES (?, ?, ?, ?, datetime('now'))";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            ps.setString(2, vehicleNumber);
            ps.setString(3, ticketId);
            ps.setString(4, action);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public synchronized List<String[]> getHistory(String keyword) {
        List<String[]> list = new ArrayList<>();
        if (inMemory) {
            String low = (keyword == null ? "" : keyword).toLowerCase();
            for (int i = memoryHistory.size() - 1; i >= 0; i--) {
                String[] r = memoryHistory.get(i);
                if (low.isEmpty() || r[0].toLowerCase().contains(low) || r[1].toLowerCase().contains(low)
                        || r[2].toLowerCase().contains(low) || r[3].toLowerCase().contains(low)) {
                    list.add(new String[]{String.valueOf(i + 1), r[0], r[1], r[2], r[3], r[4]});
                }
            }
            return list;
        }
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        String sql = "SELECT id, slotId, IFNULL(vehicleNumber,''), IFNULL(ticketId,''), action, timestamp " +
                     "FROM history_log WHERE " +
                     " CAST(slotId AS TEXT) LIKE ? OR IFNULL(vehicleNumber,'') LIKE ? " +
                     " OR IFNULL(ticketId,'') LIKE ? OR IFNULL(action,'') LIKE ? " +
                     " ORDER BY datetime(timestamp) DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt(1)),
                    String.valueOf(rs.getInt(2)),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getString(6)
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    // -------- Rental Space Management --------
    public synchronized void createRentalSpace(int slotId, String owner, double price, double latitude, double longitude) {
        if (inMemory) {
            for (SlotData s : memorySlots) {
                if (s.getSlotId() == slotId) {
                    s.setSlotType("RENTAL");
                    s.setStatus("RENTAL");
                    s.setRentalOwner(owner);
                    s.setRentalPrice(price);
                    s.setLatitude(latitude);
                    s.setLongitude(longitude);
                    logHistory(slotId, null, null, "RENTAL_CREATED");
                    AppEvents.fireDataChanged();
                    return;
                }
            }
            return;
        }
        String sql = "UPDATE parking_slots SET slotType='RENTAL', status='RENTAL', rentalOwner=?, rentalPrice=?, latitude=?, longitude=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, owner);
            ps.setDouble(2, price);
            ps.setDouble(3, latitude);
            ps.setDouble(4, longitude);
            ps.setInt(5, slotId);
            ps.executeUpdate();
            logHistory(slotId, null, null, "RENTAL_CREATED");
            AppEvents.fireDataChanged();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    public synchronized void removeRentalSpace(int slotId) {
        if (inMemory) {
            for (SlotData s : memorySlots) {
                if (s.getSlotId() == slotId) {
                    s.setSlotType(isCornerSlot(s.getSlotNumber()) ? "CHARGING" : "NORMAL");
                    s.setStatus("FREE");
                    s.setRentalOwner(null);
                    s.setRentalPrice(0.0);
                    logHistory(slotId, null, null, "RENTAL_REMOVED");
                    AppEvents.fireDataChanged();
                    return;
                }
            }
            return;
        }
        SlotData existing = getSlot(slotId);
        String restoredType = (existing != null && isCornerSlot(existing.getSlotNumber())) ? "CHARGING" : "NORMAL";
        String sql = "UPDATE parking_slots SET slotType=?, status='FREE', rentalOwner=NULL, rentalPrice=0.0 WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, restoredType);
            ps.setInt(2, slotId);
            ps.executeUpdate();
            logHistory(slotId, null, null, "RENTAL_REMOVED");
            AppEvents.fireDataChanged();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public synchronized List<SlotData> getRentalSpaces() {
        if (inMemory) {
            return memorySlots.stream().filter(SlotData::isRentalSlot).collect(Collectors.toList());
        }
        List<SlotData> list = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots WHERE slotType='RENTAL' ORDER BY floor, slotNumber";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(fromRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    // -------- Payment Management --------
    public synchronized void updatePaymentStatus(int slotId, String paymentStatus) {
        if (inMemory) {
            for (SlotData s : memorySlots) {
                if (s.getSlotId() == slotId) {
                    s.setPaymentStatus(paymentStatus);
                    logHistory(slotId, null, null, "PAYMENT_" + paymentStatus);
                    AppEvents.fireDataChanged();
                    return;
                }
            }
            return;
        }
        String sql = "UPDATE parking_slots SET paymentStatus=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentStatus);
            ps.setInt(2, slotId);
            ps.executeUpdate();
            logHistory(slotId, null, null, "PAYMENT_" + paymentStatus);
            AppEvents.fireDataChanged();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    public synchronized List<SlotData> getSlotsWithPendingPayment() {
        if (inMemory) {
            List<SlotData> out = new ArrayList<>();
            for (SlotData s : memorySlots) if ("PENDING".equals(s.getPaymentStatus()) && s.isOccupied()) out.add(s);
            return out;
        }
        List<SlotData> list = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots WHERE paymentStatus='PENDING' AND status='OCCUPIED' ORDER BY floor, slotNumber";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(fromRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
