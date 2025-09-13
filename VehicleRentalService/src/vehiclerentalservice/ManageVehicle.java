package vehiclerentalservice;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
import static vehiclerentalservice.VehicleRentalService.scanner;

public class ManageVehicle {

    private ArrayList<Vehicle> vehicles;
    private ArrayList<Rental> rentals;
    private Scanner scanner;
    private static final double MAX_PRICE = 1000.0;
    private static final double MIN_PRICE = 100.0;

    public ManageVehicle() {
        scanner = new Scanner(System.in);
        vehicles = TextFile.loadVehicles();
        rentals = TextFile.loadRentals();
    }

    public void addVehicle() {
        System.out.println("\n=== Add New Vehicle ===");
        System.out.print("Enter Vehicle ID (V0001): ");
        String id = scanner.nextLine();
        if (!isValidVehicleID(id)) {
            System.out.println("Error: Invalid Vehicle ID! Format must be V0001 ~ V9999.");
            return;
        }
        if (isDuplicateID(vehicles, id)) {
            System.out.println("Error: Vehicle ID already exists! Please try again.");
            return;
        }
        System.out.print("Enter Brand: ");
        String brand = scanner.nextLine();
        System.out.print("Enter Model: ");
        String model = scanner.nextLine();
        double price = inputPrice();
        System.out.println("Select Type: ");
        System.out.println("1. Standard CamperVan");
        System.out.println("2. Luxury CamperVan");
        System.out.print("Your Choice :");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice == 1) {
            System.out.print("Has Kitchen? (1 = Yes / 0 = No): ");
            int kitchenInt = scanner.nextInt();
            scanner.nextLine();
            boolean kitchen = (kitchenInt == 1);
            vehicles.add(new StandardCamperVan(id, brand, model, price, kitchen, true,"")); //Add true
        } else {
            System.out.print("Has Luxury Bed? (1 = Yes / 0 = No): ");
            int bedInt = scanner.nextInt();
            scanner.nextLine();
            boolean bed = (bedInt == 1);
            vehicles.add(new LuxuryCamperVan(id, brand, model, price, bed, true,"")); //Add true
        }
        //  Save to file
        TextFile.writeVehicles(vehicles);
        System.out.println("Vehicle added successfully!");
    }

    public void searchVehicle() {
        System.out.println("\n=== Search Vehicle ===");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Brand/Model");
        System.out.print("Choose option: ");
        int choice = VehicleRentalService.validation(1, 2);
        if (choice == 1) {
            System.out.print("Enter Vehicle ID: ");
            String id = scanner.nextLine();
            Vehicle v = findVehicleById(id);
            if (v != null) {
                System.out.println("\nVehicle found:");
                System.out.printf("%-6s | %-10s | %-12s | %-11s | %-8s | %-12s | %-10s | %-20s\n",
                        "ID", "Brand", "Model", "Price/Day", "Type", "Feature", "Status","Description");
                System.out.println("-".repeat(120));
                v.displayInfo(); // Subclass will output formatted content
            } else {
                System.out.println("No vehicle found with ID: " + id);
            }
        } else {
            System.out.print("Enter Brand/Model keyword: ");
            String keyword = scanner.nextLine().toLowerCase();
            boolean found = false;
            System.out.println("\n=== Search Results ===");
            System.out.printf("%-6s | %-10s | %-12s | %-11s | %-8s | %-12s | %-10s | %-20s\n",
                    "ID", "Brand", "Model", "Price/Day", "Type", "Feature", "Status","Description");
            System.out.println("-".repeat(120));
            for (Vehicle v : vehicles) {
                if (v.getBrand().toLowerCase().contains(keyword)
                        || v.getModel().toLowerCase().contains(keyword)) {
                    v.displayInfo();
                    found = true;
                }
            }
            if (!found) {
                System.out.println("No vehicle matched keyword: " + keyword);
            }
        }
    }

    public void displayAllVehicles() {
        System.out.println("\n=== All Vehicles ===");
        System.out.printf("%-6s | %-10s | %-12s | %-11s | %-8s | %-12s | %-10s | %-20s\n",
                "ID", "Brand", "Model", "Price/Day", "Type", "Feature", "Status", "Description");
        System.out.println("-".repeat(120));
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles found.");
            return;
        }
        for (Vehicle v : vehicles) {
            v.displayInfo(); // Subclass (Standard / Luxury CamperVan) will automatically display formatted content
        }
    }

    public void displayAvailableVehicles() {
        System.out.println("\n=== Available Vehicles ===");
        System.out.printf("%-6s | %-10s | %-12s | %-11s | %-8s | %-12s | %-10s | %-20s\n",
                "ID", "Brand", "Model", "Price/Day", "Type", "Feature", "Status", "Description");
        System.out.println("-".repeat(120));
        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                v.displayInfo();
            }
        }
    }

    public Vehicle findVehicleById(String id) {
        for (Vehicle v : vehicles) {
            if (v.getVehicleID().equalsIgnoreCase(id)) {
                return v;
            }
        }
        return null;
    }

    public void updateVehicle() {
        System.out.println("\n=== Update Vehicle ===");
        System.out.print("Enter Vehicle ID to update: ");
        String id = scanner.nextLine();
        Vehicle v = findVehicleById(id);
        if (v == null) {
            System.out.println("Vehicle not found!");
            return;
        }
        System.out.println("Current info:");
        v.displayInfo();
        System.out.print("Enter new Price/Day (current: " + v.getPricePerDay() + "): ");
        double newPrice = scanner.nextDouble();
        scanner.nextLine();
        if (newPrice < MIN_PRICE) {
            System.out.println("Error: Price must be at least RM" + MIN_PRICE);
        } else if (newPrice > MAX_PRICE) {
            System.out.println("Error: Price cannot exceed RM" + MAX_PRICE);
        } else {
        }
        v.setPricePerDay(newPrice);
        System.out.print("Set availability? (1 = Yes / 0 = No): ");
        int availableInt = scanner.nextInt();
        scanner.nextLine();
        v.setAvailable(availableInt);
        if (v instanceof StandardCamperVan) {
            System.out.print("Has Kitchen? (1 = Yes / 0 = No): ");
            int kitchenInt = scanner.nextInt();
            scanner.nextLine();
            ((StandardCamperVan) v).setHasKitchen(kitchenInt);
        } else if (v instanceof LuxuryCamperVan) {
            System.out.print("Has Luxury Bed? (1 = Yes / 0 = No): ");
            int bedInt = scanner.nextInt();
            scanner.nextLine();
            ((LuxuryCamperVan) v).setHasLuxuryBed(bedInt);
        }
        System.out.print("Enter new description (leave blank to keep current): ");
        String desc = scanner.nextLine();
        if (!desc.isEmpty()) {
            v.setDescription(desc);
        }

        TextFile.writeVehicles(vehicles);
        System.out.println("Vehicle updated successfully!");
    }

    public void deleteVehicle() {
        System.out.println("\n=== Delete Vehicle ===");
        System.out.print("Enter Vehicle ID to delete: ");
        String id = scanner.nextLine();
        Vehicle v = findVehicleById(id);
        if (v == null) {
            System.out.println("Vehicle not found!");
            return;
        }
        System.out.println("Vehicle found:");
        v.displayInfo();
        // Confirm delete
        System.out.print("Are you sure you want to delete this vehicle? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y")) {
            vehicles.remove(v);
            TextFile.writeVehicles(vehicles); // ✅ Save to file
            System.out.println("Vehicle deleted successfully!");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    public void sortMenu() {
        int choice;
        do {
            System.out.println("\n=== Vehicle Sorting Menu ===");
            System.out.println("1. Sort by Vehicle ID");
            System.out.println("2. Sort by Price (Low -> High)");
            System.out.println("3. Sort by Brand (A -> Z)");
            System.out.println("4. Sort by Availability");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter your choice: ");
            choice = VehicleRentalService.validation(0, 4);
            switch (choice) {
                case 1:
                    sortByID(vehicles);
                    System.out.println("\n--- Vehicles Sorted by ID ---");
                    displayList(vehicles);
                    break;
                case 2:
                    sortByPrice(vehicles);
                    System.out.println("\n--- Vehicles Sorted by Price ---");
                    displayList(vehicles);
                    break;
                case 3:
                    sortByBrand(vehicles);
                    System.out.println("\n--- Vehicles Sorted by Brand ---");
                    displayList(vehicles);
                    break;
                case 4:
                    sortByAvailability(vehicles);
                    System.out.println("\n--- Vehicles Sorted by Availability ---");
                    displayList(vehicles);
                    break;
                case 0:
                    System.out.println("Returning to Main Menu...");
                    break;
                default:
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 0);
    }

    // Sort by ID
    public static void sortByID(ArrayList<Vehicle> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).getVehicleID().compareToIgnoreCase(list.get(j + 1).getVehicleID()) > 0) {
                    Vehicle temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    // Sort by Price (Low -> High)
    public static void sortByPrice(ArrayList<Vehicle> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).getPricePerDay() > list.get(j + 1).getPricePerDay()) {
                    Vehicle temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    // Sort by Brand
    public static void sortByBrand(ArrayList<Vehicle> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).getBrand().compareToIgnoreCase(list.get(j + 1).getBrand()) > 0) {
                    Vehicle temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    // Sort by Availability (Available > Not Available)
    public static void sortByAvailability(ArrayList<Vehicle> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (!list.get(j).isAvailable() && list.get(j + 1).isAvailable()) {
                    Vehicle temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    private void displayList(ArrayList<Vehicle> vehicles) {
        System.out.println("ID     | Brand      | Model        | Price/Day   | Type     | Feature      | Status     | Description");
        System.out.println("-".repeat(120));
        for (Vehicle v : vehicles) {
            v.displayInfo();
        }
    }

    public void generateSummaryReport() {
        System.out.println("\n=== Vehicle Summary Report ===");
        int totalVehicles = vehicles.size();
        int availableCount = 0;
        int rentedCount = 0;
        int standardCount = 0;
        int luxuryCount = 0;
        double totalPrice = 0;
        Vehicle mostExpensive = null;
        Vehicle cheapest = null;
        if (mostExpensive != null) {
            System.out.printf("Most Expensive Vehicle : %s (RM %.2f)%n",
                    mostExpensive.getVehicleID(), mostExpensive.getPricePerDay());
        }
        if (cheapest != null) {
            System.out.printf("Cheapest Vehicle       : %s (RM %.2f)%n",
                    cheapest.getVehicleID(), cheapest.getPricePerDay());
        }
        // Display Available Vehicles
        System.out.println("\n--- Available Vehicles ---");
        System.out.printf("%-6s | %-10s | %-12s | %-11s | %-8s | %-12s | %-10s | %-20s\n",
                "ID", "Brand", "Model", "Price/Day", "Type", "Feature", "Status", "Description");
        System.out.println("-".repeat(120));
        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                v.displayInfo();
            }
        }
        //  Display Not Available Vehicles
        System.out.println("\n--- Not Available Vehicles ---");
        System.out.printf("%-6s | %-10s | %-12s | %-11s | %-8s | %-12s | %-10s | %-20s\n",
                "ID", "Brand", "Model", "Price/Day", "Type", "Feature", "Status", "Description");
        System.out.println("-".repeat(120));
        for (Vehicle v : vehicles) {
            if (!v.isAvailable()) {
                v.displayInfo();
            }
        }
        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                availableCount++;
            } else {
                rentedCount++;
            }
            if (v instanceof StandardCamperVan) {
                standardCount++;
            } else if (v instanceof LuxuryCamperVan) {
                luxuryCount++;
            }
            totalPrice += v.getPricePerDay();
            if (mostExpensive == null || v.getPricePerDay() > mostExpensive.getPricePerDay()) {
                mostExpensive = v;
            }
            if (cheapest == null || v.getPricePerDay() < cheapest.getPricePerDay()) {
                cheapest = v;
            }
        }
        double averagePrice = (totalVehicles > 0) ? totalPrice / totalVehicles : 0;
        // Summary statistics
        System.out.println("\nTotal Vehicles         : " + totalVehicles);
        System.out.println("Available Vehicles     : " + availableCount);
        System.out.println("Rented Vehicles        : " + rentedCount);
        System.out.println("Standard CamperVans    : " + standardCount);
        System.out.println("Luxury CamperVans      : " + luxuryCount);
        System.out.printf("Average Price/Day      : RM %.2f%n", averagePrice);
    }

    public void vehicleRentalReport(ArrayList<Rental> rentals) {
        System.out.println("\n================ VEHICLE RENTAL SUMMARY REPORT ================");
        System.out.printf("%-8s | %-15s | %-18s | %-13s | %-15s | %-12s%n",
                "ID", "Brand", "Model", "Times Rented", "Total Revenue", "Last Rented");
        System.out.println("--------------------------------------------------------------------------------------------");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Vehicle v : vehicles) {
            String vid = v.getVehicleID();
            int count = 0;
            double revenue = 0.0;
            LocalDate lastDate = null;
            for (Rental r : rentals) {
                if (r.getVehicleID().equalsIgnoreCase(vid)) {
                    count++;
                    revenue += r.getTotalAmount();
                    if (lastDate == null || r.getEndDate().isAfter(lastDate)) {
                        lastDate = r.getEndDate();
                    }
                }
            }
            String lastRented = (lastDate == null) ? "N/A" : lastDate.format(fmt);

            System.out.printf("%-8s | %-15s | %-18s | %-13d | RM%-13.2f | %-12s%n",
                    vid,
                    v.getBrand().length() > 15 ? v.getBrand().substring(0, 12) + "..." : v.getBrand(),
                    v.getModel().length() > 18 ? v.getModel().substring(0, 15) + "..." : v.getModel(),
                    count,
                    revenue,
                    lastRented);
        }

        System.out.println("\n================ MONTHLY RENTAL HISTOGRAM ================");

        if (rentals == null || rentals.isEmpty()) {
            System.out.println("No rentals available to build histogram.");
            return;
        }

        // 1. Find the earliest and latest YearMonth
        YearMonth minYM = YearMonth.from(rentals.get(0).getStartDate());
        YearMonth maxYM = minYM;
        for (Rental r : rentals) {
            YearMonth ym = YearMonth.from(r.getStartDate());
            if (ym.isBefore(minYM)) {
                minYM = ym;
            }
            if (ym.isAfter(maxYM)) {
                maxYM = ym;
            }
        }

        // 2. Create the list of months
        ArrayList<YearMonth> months = new ArrayList<>();
        YearMonth cur = minYM;
        while (!cur.isAfter(maxYM)) {
            months.add(cur);
            cur = cur.plusMonths(1);
        }

        // 3. Corresponding count list
        ArrayList<Integer> counts = new ArrayList<>(Collections.nCopies(months.size(), 0));
        for (Rental r : rentals) {
            YearMonth ym = YearMonth.from(r.getStartDate());
            int idx = months.indexOf(ym); // Find the corresponding position

            if (idx != -1) {
                counts.set(idx, counts.get(idx) + 1);
            }
        }

        // 4. Print the histogram
        int maxCount = 0;
        for (int c : counts) {
            if (c > maxCount) {
                maxCount = c;
            }
        }

        int colWidth = 10;
        for (int level = maxCount; level >= 1; level--) {
            StringBuilder line = new StringBuilder();
//            line.append(String.format("%2d | ", level)); // Left y-axis
            for (int c : counts) {
                String cell = (c >= level) ? "*" : " ";
                line.append(padCenter(cell, colWidth));
            }
            System.out.println(line);
        }

        // Separator line
        System.out.println("-".repeat(colWidth * months.size()));

        // Print month labels
        DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("MM/yyyy");
        StringBuilder monthLine = new StringBuilder();
        for (YearMonth ym : months) {
            monthLine.append(padCenter(ym.format(monthFmt), colWidth));
        }
        System.out.println(monthLine);

        // Print numbers
        StringBuilder countLine = new StringBuilder();
        for (int c : counts) {
            countLine.append(padCenter(String.valueOf(c), colWidth));
        }
        System.out.println(countLine);
    }

    public static boolean isDuplicateID(ArrayList<Vehicle> vehicles, String id) {
        for (Vehicle v : vehicles) {
            if (v.getVehicleID().equalsIgnoreCase(id)) {
                return true; // Duplicate found
            }
        }
        return false; // No duplicate
    }

    private double inputPrice() {
        double price;
        while (true) {
            System.out.print("Enter Price/Day: ");
            price = scanner.nextDouble();
            scanner.nextLine();
            if (price < MIN_PRICE) {
                System.out.println("Error: Price must be at least RM" + MIN_PRICE);
            } else if (price > MAX_PRICE) {
                System.out.println("Error: Price cannot exceed RM" + MAX_PRICE);
            } else {
                break; // Valid, exit loop
            }
        }
        return price;
    }

    private boolean isValidVehicleID(String id) {
        if (!id.matches("[V][0-9]{4}")) {
            return false;
        }
        if (id.charAt(0) == 'V') {
            int number = Integer.parseInt(id.substring(1));
            return number <= 9999; // max number is 9999
        }
        return true;
    }

    private String padCenter(String s, int width) {
        if (s == null) {
            s = "";
        }
        if (s.length() >= width) {
            return s.substring(0, width);
        }
        int totalPadding = width - s.length();
        int left = totalPadding / 2;
        int right = totalPadding - left;
        return " ".repeat(left) + s + " ".repeat(right);
    }

    public void reportMenu() {
        int option;
        do {
            System.out.println("\n====== Report Management ======");
            System.out.println("1. Report Inventory");
            System.out.println("2. Report Rental Report");
            System.out.println("3. Back");
            option = VehicleRentalService.validation(1, 3);
            switch (option) {
                case 1:
                    generateSummaryReport();
                    break;
                case 2:
                    vehicleRentalReport(rentals);
                    break;
                case 0:
                    break;
            }
        } while (option != 3);
    }

    public void vehicleMenu() {
        int option;
        do {
            System.out.println("\n====== Vehicle Management ======");
            System.out.println("1. Add Vehicle");
            System.out.println("2. Display Available Vehicles");
            System.out.println("3. Display All Vehicles");
            System.out.println("4. Update Vehicle");
            System.out.println("5. Delete Vehicle");
            System.out.println("6. Search Vehicle");
            System.out.println("7. Sort Vehicle");
            System.out.println("8. Report ");
            System.out.println("9. Back");
            option = VehicleRentalService.validation(1, 9);
            switch (option) {
                case 1:
                    addVehicle();
                    break;
                case 2:
                    displayAvailableVehicles();
                    break;
                case 3:
                    displayAllVehicles();
                    break;
                case 4:
                    updateVehicle();
                    break;
                case 5:
                    deleteVehicle();
                    break;
                case 6:
                    searchVehicle();
                    break;
                case 7:
                    sortMenu();
                    break;
                case 8:
                    reportMenu();
                    break;
                case 9:
                    break;
            }
        } while (option != 9);
    }
}
