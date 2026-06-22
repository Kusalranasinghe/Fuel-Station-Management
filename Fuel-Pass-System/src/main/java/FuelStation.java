import java.util.*;

public class FuelStation {
    private String stationId;
    private String stationName;
    private String password;
    private Map<FuelType, Double> stock;
    private List<FuelRequest> pendingRequests;

    public FuelStation(String stationId, String stationName, String password) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.password = password;
        this.stock = new HashMap<>();
        this.pendingRequests = new ArrayList<>();

        stock.put(FuelType.OCTANE_92,    500.0);
        stock.put(FuelType.OCTANE_95,    800.0);
        stock.put(FuelType.DIESEL,       600.0);
        stock.put(FuelType.SUPER_DIESEL, 300.0);
    }

    public boolean authenticate(String password) { return this.password.equals(password); }
    public String getStationId() { return stationId; }
    public String getStationName() { return stationName; }

    public boolean hasEnoughStock(FuelType fuelType, double amount) {
        return stock.getOrDefault(fuelType, 0.0) >= amount;
    }

    public void deductStock(FuelType fuelType, double amount) {
        stock.put(fuelType, stock.get(fuelType) - amount);
    }

    public void refillStock(FuelType fuelType, double amount) {
        stock.put(fuelType, stock.getOrDefault(fuelType, 0.0) + amount);
        System.out.printf("✅ %.1fL of %s added. New stock: %.1fL%n",
                amount, fuelType, stock.get(fuelType));
    }

    public void addRequest(FuelRequest request) {
        pendingRequests.add(request);
        System.out.println("📨 New request received: " + request);
    }

    public void displayStock() {
        System.out.println("\n========== STATION: " + stationName + " ==========");
        System.out.printf("%-20s : %.1f L%n", "Octane 92",    stock.getOrDefault(FuelType.OCTANE_92, 0.0));
        System.out.printf("%-20s : %.1f L%n", "Octane 95",    stock.getOrDefault(FuelType.OCTANE_95, 0.0));
        System.out.printf("%-20s : %.1f L%n", "Auto Diesel",  stock.getOrDefault(FuelType.DIESEL, 0.0));
        System.out.printf("%-20s : %.1f L%n", "Super Diesel", stock.getOrDefault(FuelType.SUPER_DIESEL, 0.0));
        System.out.println("=============================================");
    }

    public void displayPendingRequests() {
        System.out.println("\n--- Pending Requests ---");
        List<FuelRequest> pending = getPendingRequests();
        if (pending.isEmpty()) {
            System.out.println("No pending requests.");
        } else {
            for (int i = 0; i < pending.size(); i++)
                System.out.println((i + 1) + ". " + pending.get(i));
        }
    }

    public List<FuelRequest> getPendingRequests() {
        List<FuelRequest> pending = new ArrayList<>();
        for (FuelRequest r : pendingRequests)
            if (r.getStatus() == RequestStatus.PENDING) pending.add(r);
        return pending;
    }
}