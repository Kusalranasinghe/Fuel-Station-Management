public class FuelRequest {
    private String requestId;
    private String vehiclePlate;
    private FuelType fuelType;
    private double amount;
    private String stationId;
    private String date;
    private RequestStatus status;

    public FuelRequest(String vehiclePlate, FuelType fuelType, double amount, String stationId) {
        this.requestId = "REQ" + System.currentTimeMillis();
        this.vehiclePlate = vehiclePlate;
        this.fuelType = fuelType;
        this.amount = amount;
        this.stationId = stationId;
        this.date = new java.util.Date().toString();
        this.status = RequestStatus.PENDING;
    }

    public String getRequestId() { return requestId; }
    public String getVehiclePlate() { return vehiclePlate; }
    public FuelType getFuelType() { return fuelType; }
    public double getAmount() { return amount; }
    public String getStationId() { return stationId; }
    public String getDate() { return date; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Request[%s] | Plate: %s | Fuel: %s | Amount: %.1fL | Status: %s",
                requestId, vehiclePlate, fuelType, amount, status);
    }
}