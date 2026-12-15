public class SlotData {
    private int slotId;
    private int floor;
    private int slotNumber;
    private String status;       // "FREE", "OCCUPIED", "RESERVED", "RENTAL"
    private String slotType;     // "NORMAL", "CHARGING", "RENTAL"
    private String reserver;     // if reserved
    private String vehicleNumber;// if occupied
    private String ticketId;     // if occupied
    private String paymentStatus; // "PENDING", "PAID", "LATER"
    private String rentalOwner;  // for rental spaces
    private double rentalPrice;  // for rental spaces
    private double latitude;     // GPS latitude for rental spaces
    private double longitude;    // GPS longitude for rental spaces

    public SlotData(int slotId, int floor, int slotNumber, String status,
                    String reserver, String vehicleNumber, String ticketId) {
        this(slotId, floor, slotNumber, status, "NORMAL", reserver, vehicleNumber, ticketId, "PENDING", null, 0.0, 0.0, 0.0);
    }

    public SlotData(int slotId, int floor, int slotNumber, String status, String slotType,
                    String reserver, String vehicleNumber, String ticketId, String paymentStatus,
                    String rentalOwner, double rentalPrice, double latitude, double longitude) {
        this.slotId = slotId;
        this.floor = floor;
        this.slotNumber = slotNumber;
        this.status = status;
        this.slotType = slotType;
        this.reserver = reserver;
        this.vehicleNumber = vehicleNumber;
        this.ticketId = ticketId;
        this.paymentStatus = paymentStatus;
        this.rentalOwner = rentalOwner;
        this.rentalPrice = rentalPrice;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int getSlotId() { return slotId; }
    public int getFloor() { return floor; }
    public int getSlotNumber() { return slotNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSlotType() { return slotType; }
    public void setSlotType(String slotType) { this.slotType = slotType; }
    public String getReserver() { return reserver; }
    public void setReserver(String reserver) { this.reserver = reserver; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getRentalOwner() { return rentalOwner; }
    public void setRentalOwner(String rentalOwner) { this.rentalOwner = rentalOwner; }
    public double getRentalPrice() { return rentalPrice; }
    public void setRentalPrice(double rentalPrice) { this.rentalPrice = rentalPrice; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getSlotName() { 
        String prefix = "CHARGING".equals(slotType) ? "⚡" : "RENTAL".equals(slotType) ? "🏠" : "";
        return prefix + "F" + floor + "P" + slotNumber; 
    }

    public boolean isFree()      { return "FREE".equals(status); }
    public boolean isOccupied()  { return "OCCUPIED".equals(status); }
    public boolean isReserved()  { return "RESERVED".equals(status); }
    public boolean isRental()    { return "RENTAL".equals(status); }
    public boolean isCharging()  { return "CHARGING".equals(slotType); }
    public boolean isRentalSlot() { return "RENTAL".equals(slotType); }
    public boolean isPaid()      { return "PAID".equals(paymentStatus); }
    public boolean isPaymentPending() { return "PENDING".equals(paymentStatus); }
}
