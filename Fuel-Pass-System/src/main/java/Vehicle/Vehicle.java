import java.util.*;

public class Vehicle {
    private Owner owner;
    private String licensePlate;
    private String model;
    private VehicleType vehicleType;
    private FuelType fuelType;
    private double weeklyQuota;
    private double usedThisWeek;
    private String password;
    private List<FuelRequest> history;

    private static double getQuota(VehicleType type) {
        switch (type) {
            case CAR:           return 20.0;
            case BIKE:          return 10.0;
            case THREE_WHEELER: return 8.0;
            case VAN:           return 40.0;
            case BUS:           return 80.0;
            default:            return 0.0;
        }
    }

    private static FuelType assignFuel(VehicleType type) {
        switch (type) {
            case CAR:           return FuelType.OCTANE_95;
            case BIKE:
            case THREE_WHEELER: return FuelType.OCTANE_92;
            case VAN:
            case BUS:           return FuelType.DIESEL;
            default:            return FuelType.DIESEL;
        }
    }

    public Vehicle(Owner owner, String licensePlate, String model,
                   VehicleType vehicleType, String password) {
        this.owner = owner;
        this.licensePlate = licensePlate;
        this.model = model;
        this.vehicleType = vehicleType;
        this.fuelType = assignFuel(vehicleType);
        this.weeklyQuota = getQuota(vehicleType);
        this.usedThisWeek = 0.0;
        this.password = password;
        this.history = new ArrayList<>();
    }

    public boolean authenticate(String password) { return this.password.equals(password); }
    public double getRemainingQuota() { return weeklyQuota - usedThisWeek; }
    public boolean canRequest(double amount) { return amount <= getRemainingQuota(); }
    public void addUsage(double amount) { this.usedThisWeek += amount; }
    public void addToHistory(FuelRequest request) { history.add(request); }

    public String getLicensePlate() { return licensePlate; }
    public Owner getOwner() { return owner; }
    public String getModel() { return model; }
    public VehicleType getVehicleType() { return vehicleType; }
    public FuelType getFuelType() { return fuelType; }
    public double getWeeklyQuota() { return weeklyQuota; }
    public double getUsedThisWeek() { return usedThisWeek; }
    public List<FuelRequest> getHistory() { return history; }

    public void displayDashboard() {
        System.out.println("\n========== VEHICLE DASHBOARD ==========");
        System.out.println(owner);
        System.out.printf("Vehicle   : %s (%s)%n", model, licensePlate);
        System.out.printf("Type      : %s%n", vehicleType);
        System.out.printf("Fuel Type : %s%n", fuelType);
        System.out.printf("Weekly Quota   : %.1f L%n", weeklyQuota);
        System.out.printf("Used This Week : %.1f L%n", usedThisWeek);
        System.out.printf("Remaining      : %.1f L%n", getRemainingQuota());
        System.out.println("=======================================");
    }

    public void displayHistory() {
        System.out.println("\n--- Fill History ---");
        if (history.isEmpty()) {
            System.out.println("No history yet.");
        } else {
            for (FuelRequest r : history) System.out.println(r);
        }
    }
}