import java.util.*;

public class FuelSystem {
    private Map<String, Vehicle> vehicles;
    private Map<String, FuelStation> stations;
    private Scanner scanner;

    public FuelSystem() {
        vehicles = new HashMap<>();
        stations = new HashMap<>();
        scanner = new Scanner(System.in);
        loadDemoData();
    }

    private void loadDemoData() {
        Owner o1 = new Owner("Kamal Perera", "901234567V", "0711234567");
        vehicles.put("WP-CAB-1234", new Vehicle(o1, "WP-CAB-1234", "Toyota Aqua", VehicleType.CAR, "1234"));

        Owner o2 = new Owner("Sunil Bandara", "852345678V", "0771234567");
        vehicles.put("CP-AB-5678", new Vehicle(o2, "CP-AB-5678", "Honda CB150", VehicleType.BIKE, "pass"));

        stations.put("STN001", new FuelStation("STN001", "Ceypetco Nugegoda", "admin"));
        stations.put("STN002", new FuelStation("STN002", "Shell Bambalapitiya", "admin"));
    }

    public void start() {
        while (true) {
            System.out.println("\n==============================");
            System.out.println("   SRI LANKA FUEL PASS SYSTEM  ");
            System.out.println("===============================");
            System.out.println("  1. Login as Vehicle          ");
            System.out.println("  2. Login as Fuel Station     ");
            System.out.println("  3. Register Vehicle          ");
            System.out.println("  4. Exit                      ");
            System.out.println("=================================");
            System.out.print("Select option: ");

            switch (getIntInput()) {
                case 1: vehicleLogin(); break;
                case 2: stationLogin(); break;
                case 3: registerVehicle(); break;
                case 4: System.out.println("Goodbye!"); return;
                default: System.out.println("❌ Invalid option.");
            }
        }
    }

    private void registerVehicle() {
        System.out.println("\n===== REGISTER VEHICLE =====");
        System.out.print("Full Name    : "); String name  = scanner.nextLine();
        System.out.print("NIC          : "); String nic   = scanner.nextLine();
        System.out.print("Phone        : "); String phone = scanner.nextLine();
        System.out.print("Password     : "); String pass  = scanner.nextLine();
        System.out.print("License Plate: "); String plate = scanner.nextLine().toUpperCase();
        System.out.print("Model        : "); String model = scanner.nextLine();

        System.out.println("Vehicle Type:");
        System.out.println("  1. Car (Octane 95) — 20L/week");
        System.out.println("  2. Bike (Octane 92) — 10L/week");
        System.out.println("  3. Three-Wheeler (Octane 92) — 8L/week");
        System.out.println("  4. Van (Diesel) — 40L/week");
        System.out.println("  5. Bus (Diesel) — 80L/week");
        System.out.print("Select: ");

        VehicleType type;
        switch (getIntInput()) {
            case 1: type = VehicleType.CAR; break;
            case 2: type = VehicleType.BIKE; break;
            case 3: type = VehicleType.THREE_WHEELER; break;
            case 4: type = VehicleType.VAN; break;
            case 5: type = VehicleType.BUS; break;
            default: System.out.println("❌ Invalid type."); return;
        }

        if (vehicles.containsKey(plate)) { System.out.println("❌ Plate already registered!"); return; }

        vehicles.put(plate, new Vehicle(new Owner(name, nic, phone), plate, model, type, pass));
        System.out.println("✅ Vehicle registered successfully!");
    }

    private void vehicleLogin() {
        System.out.println("\n===== VEHICLE LOGIN =====");
        System.out.print("License Plate: "); String plate = scanner.nextLine().toUpperCase();
        System.out.print("Password     : "); String pass  = scanner.nextLine();

        Vehicle vehicle = vehicles.get(plate);
        if (vehicle == null || !vehicle.authenticate(pass)) { System.out.println("❌ Invalid credentials!"); return; }
        vehicleMenu(vehicle);
    }

    private void vehicleMenu(Vehicle vehicle) {
        while (true) {
            vehicle.displayDashboard();
            System.out.println("1. Request Fuel Fill\n2. View Fill History\n3. Logout");
            System.out.print("Select: ");
            switch (getIntInput()) {
                case 1: requestFuel(vehicle); break;
                case 2: vehicle.displayHistory(); break;
                case 3: return;
                default: System.out.println("❌ Invalid option.");
            }
        }
    }

    private void requestFuel(Vehicle vehicle) {
        List<String> ids = new ArrayList<>(stations.keySet());
        System.out.println("\n--- Available Stations ---");
        for (int i = 0; i < ids.size(); i++) {
            FuelStation s = stations.get(ids.get(i));
            System.out.printf("%d. %s (%s)%n", i + 1, s.getStationName(), s.getStationId());
        }
        System.out.print("Select station: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= ids.size()) { System.out.println("❌ Invalid station."); return; }

        FuelStation station = stations.get(ids.get(idx));
        System.out.printf("Remaining quota: %.1fL | Fuel: %s%n", vehicle.getRemainingQuota(), vehicle.getFuelType());
        System.out.print("Amount (L): ");
        double amount;
        try { amount = Double.parseDouble(scanner.nextLine()); }
        catch (NumberFormatException e) { System.out.println("❌ Invalid amount."); return; }

        if (!vehicle.canRequest(amount)) { System.out.printf("❌ Exceeds quota! Max: %.1fL%n", vehicle.getRemainingQuota()); return; }
        if (!station.hasEnoughStock(vehicle.getFuelType(), amount)) { System.out.println("❌ Insufficient stock!"); return; }

        FuelRequest req = new FuelRequest(vehicle.getLicensePlate(), vehicle.getFuelType(), amount, station.getStationId());
        station.addRequest(req);
        vehicle.addToHistory(req);
        System.out.println("✅ Request sent to " + station.getStationName());
    }

    private void stationLogin() {
        System.out.println("\n===== STATION LOGIN =====");
        System.out.print("Station ID: "); String id   = scanner.nextLine().toUpperCase();
        System.out.print("Password  : "); String pass = scanner.nextLine();

        FuelStation station = stations.get(id);
        if (station == null || !station.authenticate(pass)) { System.out.println("❌ Invalid credentials!"); return; }
        stationMenu(station);
    }

    private void stationMenu(FuelStation station) {
        while (true) {
            station.displayStock();
            System.out.println("1. View Pending Requests\n2. Accept/Reject Request\n3. Refill Stock\n4. Logout");
            System.out.print("Select: ");
            switch (getIntInput()) {
                case 1: station.displayPendingRequests(); break;
                case 2: handleRequest(station); break;
                case 3: refillStock(station); break;
                case 4: return;
                default: System.out.println("❌ Invalid option.");
            }
        }
    }

    private void handleRequest(FuelStation station) {
        List<FuelRequest> pending = station.getPendingRequests();
        if (pending.isEmpty()) { System.out.println("No pending requests."); return; }

        station.displayPendingRequests();
        System.out.print("Select request number: ");
        int idx = getIntInput() - 1;
        if (idx < 0 || idx >= pending.size()) { System.out.println("❌ Invalid."); return; }

        FuelRequest req = pending.get(idx);
        System.out.println("1. Accept   2. Reject");
        System.out.print("Choice: ");
        int action = getIntInput();

        if (action == 1) {
            if (!station.hasEnoughStock(req.getFuelType(), req.getAmount())) { System.out.println("❌ Not enough stock!"); return; }
            station.deductStock(req.getFuelType(), req.getAmount());
            req.setStatus(RequestStatus.COMPLETED);
            Vehicle v = vehicles.get(req.getVehiclePlate());
            if (v != null) v.addUsage(req.getAmount());
            System.out.printf("✅ %.1fL dispensed to %s.%n", req.getAmount(), req.getVehiclePlate());
        } else if (action == 2) {
            req.setStatus(RequestStatus.REJECTED);
            System.out.println("❌ Request rejected.");
        }
    }

    private void refillStock(FuelStation station) {
        System.out.println("1.Octane 92  2.Octane 95  3.Diesel  4.Super Diesel");
        System.out.print("Select fuel type: ");
        FuelType fuelType;
        switch (getIntInput()) {
            case 1: fuelType = FuelType.OCTANE_92; break;
            case 2: fuelType = FuelType.OCTANE_95; break;
            case 3: fuelType = FuelType.DIESEL; break;
            case 4: fuelType = FuelType.SUPER_DIESEL; break;
            default: System.out.println("❌ Invalid."); return;
        }
        System.out.print("Amount to add (L): ");
        try { station.refillStock(fuelType, Double.parseDouble(scanner.nextLine())); }
        catch (NumberFormatException e) { System.out.println("❌ Invalid amount."); }
    }

    private int getIntInput() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}