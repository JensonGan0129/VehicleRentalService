package vehiclerentalservice;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class ManageRental {

    private ArrayList<Rental> rentals;
    private ArrayList<Vehicle> vehicles;
    private ArrayList<Member> members;
    private Scanner scanner;
    private static int rentalCounter = 1001; // Starting rental ID

    public ManageRental() {
        this.rentals = new ArrayList<>();
        this.vehicles = TextFile.loadVehicles();
        this.members = TextFile.loadMember();
        this.scanner = new Scanner(System.in);
        // Load existing rentals and update counter
        loadRentals();
    }

    private void loadRentals() {
        // This method would load rentals from file
        // For now, initialize with empty list
        // You can implement TextFile.loadRentals() method later
        try {
            this.rentals = TextFile.loadRentals();
            // Update counter based on existing rentals
            for (Rental rental : rentals) {
                int id = Integer.parseInt(rental.getRentalID().substring(1));
                if (id >= rentalCounter) {
                    rentalCounter = id + 1;
                }
            }
        } catch (Exception e) {
            this.rentals = new ArrayList<>();
        }
    }

    // Method to rent a vehicle - Main rental functionality
    public void rentVehicle(String memberID) {
        System.out.println("\n=== Rent a Vehicle ===");

        refreshMemberData();
        
        // Find member
        Member currentMember = findMemberById(memberID);
        if (currentMember == null) {
            System.out.println("Member not found!");
            return;
        }

        // Display available vehicles
        displayAvailableVehicles();
        if (getAvailableVehiclesCount() == 0) {
            System.out.println("No vehicles available for rent.");
            return;
        }

        // Get vehicle selection
        System.out.print("Enter Vehicle ID to rent / Enter 0 to Exit: ");
        String vehicleID = scanner.nextLine().trim();

        if (vehicleID.equals("0")) {
            System.out.println("Rental cancelled. Returning to menu...");
            return;
        }

        Vehicle selectedVehicle = findAvailableVehicleById(vehicleID);
        if (selectedVehicle == null) {
            System.out.println("Vehicle not found or not available!");
            return;
        }

        // Get rental dates
        LocalDate startDate = getRentalStartDate();
        if (startDate == null) {
            return;
        }

        LocalDate endDate = getRentalEndDate(startDate);
        if (endDate == null) {
            return;
        }

        // Calculate rental details
        int days = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double totalAmount = days * selectedVehicle.getPricePerDay();

        // Display rental summary
        System.out.println("\n=== Rental Summary ===");
        System.out.println("Customer: " + currentMember.getName());
        System.out.println("Vehicle: " + selectedVehicle.getBrand() + " " + selectedVehicle.getModel());
        System.out.println("Start Date: " + startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        System.out.println("End Date: " + endDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        System.out.println("Rental Days: " + days);
        System.out.println("Daily Rate: RM" + String.format("%.2f", selectedVehicle.getPricePerDay()));
        System.out.println("Total Amount: RM" + String.format("%.2f", totalAmount));

        // Confirm rental
        System.out.print("Confirm rental? (1 = Yes, 0 = No): ");
        int confirm = validation(0, 1);

        if (confirm == 1) {
            Report.generateReport(currentMember,
                    selectedVehicle,
                    days,
                    selectedVehicle.getPricePerDay(),
                    startDate,
                    endDate);
        } else {
            System.out.println("Rental cancelled.");
        }
    }

    // Method to return a rented vehicle
    public void returnVehicle(String memberID) {
        System.out.println("\n=== Return a Vehicle ===");

        loadRentals();

        // Display active rentals for this member
        ArrayList<Rental> activeRentals = getActiveRentalsByMember(memberID);

        if (activeRentals.isEmpty()) {
            System.out.println("No active rentals found for your account.");
            return;
        }

        System.out.println("Your Active Rentals:");
        displayRentalHeader();
        for (Rental rental : activeRentals) {
            rental.displayRentalInfo();
        }

        System.out.print("Enter Rental ID to return: ");
        String rentalID = scanner.nextLine().trim();

        Rental rentalToReturn = findActiveRentalById(rentalID, memberID);
        if (rentalToReturn == null) {
            System.out.println("Rental not found or not active!");
            return;
        }

        // Display rental details
        System.out.println(rentalToReturn.toString());

        // Check for late return
        LocalDate today = LocalDate.now();
        if (today.isAfter(rentalToReturn.getEndDate())) {
            long overdueDays = java.time.temporal.ChronoUnit.DAYS.between(rentalToReturn.getEndDate(), today);
            double lateFee = overdueDays * rentalToReturn.getDailyRate() * 1.5;
            System.out.println("\nWARNING: Vehicle is " + overdueDays + " day(s) overdue!");
            System.out.println("Late fee: RM" + String.format("%.2f", lateFee));
            System.out.println("New total amount: RM" + String.format("%.2f",
                    rentalToReturn.getTotalAmount() + lateFee));
        }

        // Confirm return
        System.out.print("\nConfirm vehicle return? (1 = Yes, 0 = No)\n");
        int confirm = validation(0, 1);

        if (confirm == 1) {
            // Complete the rental
            rentalToReturn.completeRental();

            // Update vehicle availability
            Vehicle returnedVehicle = findVehicleById(rentalToReturn.getVehicleID());
            if (returnedVehicle != null) {
                returnedVehicle.setAvailable(true);
            }

            // Save to files
            saveRentals();
            TextFile.writeVehicles(vehicles);

            System.out.println("\nVehicle returned successfully!");
        } else {
            System.out.println("\nReturn cancelled.");
        }
    }

    // Method to display rental history
    public void displayRentalHistory(String memberID) {
        System.out.println("\n=== Your Rental History ===");

        ArrayList<Rental> memberRentals = getRentalsByMember(memberID);

        if (memberRentals.isEmpty()) {
            System.out.println("No rental history found.");
            return;
        }

        displayRentalHeaderWithReturn();
        for (Rental rental : memberRentals) {
            displayRentalRowWithReturn(rental);
        }

        // Display summary statistics
        displayRentalStatistics(memberRentals);
    }
    
    private void displayRentalHeaderWithReturn() {
        System.out.println("===========================================================================================================================================================================================");
        System.out.printf("%-8s | %-10s | %-15s | %-8s | %-12s | %-12s | %-12s | %-12s | %-10s | %-12s | %-12s%n",
                "RentalID", "MemberID", "Customer", "VehicleID", "Brand", "Model", "Start Date", "End Date", "Days", "Amount", "Return Date");
        System.out.println("===========================================================================================================================================================================================");
    }    

    // Method for staff to view all rentals
    public void displayAllRentals() {
        System.out.println("\n=== All Rental Records ===");

        if (rentals.isEmpty()) {
            System.out.println("No rental records found.");
            return;
        }

        displayRentalHeaderWithReturn();
        for (Rental rental : rentals) {
            displayRentalRowWithReturn(rental); // Use new method
        }
    }
    
    private void displayRentalRowWithReturn(Rental rental) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Determine what to show in return date column
        String returnDateStr;
        if (rental.getActualReturnDate() != null) {
            returnDateStr = rental.getActualReturnDate().format(formatter);
        } else if (rental.getStatus().equals("ACTIVE")) {
            returnDateStr = "Not Returned";
        } else {
            returnDateStr = "N/A";
        }

        // Display the formatted row
        System.out.printf("%-8s | %-10s | %-15s | %-8s | %-12s | %-12s | %-12s | %-12s | %-10s | RM%-9.2f | %-12s%n",
                rental.getRentalID(),
                rental.getCustomerID(),
                rental.getCustomerName().length() > 15 ? rental.getCustomerName().substring(0, 12) + "..." : rental.getCustomerName(),
                rental.getVehicleID(),
                rental.getVehicleBrand().length() > 12 ? rental.getVehicleBrand().substring(0, 9) + "..." : rental.getVehicleBrand(),
                rental.getVehicleModel().length() > 12 ? rental.getVehicleModel().substring(0, 9) + "..." : rental.getVehicleModel(),
                rental.getStartDate().format(formatter),
                rental.getEndDate().format(formatter),
                rental.getDays(),
                rental.getTotalAmount(),
                returnDateStr);
    }    

    // Method to display overdue rentals (for staff)
    public void displayOverdueRentals() {
        System.out.println("\n=== Overdue Rentals ===");

        boolean foundOverdue = false;
        displayRentalHeaderWithReturn();

        for (Rental rental : rentals) {
            if (rental.isOverdue()) {
                displayRentalRowWithReturn(rental); // Use new method
                foundOverdue = true;
            }
        }

        if (!foundOverdue) {
            System.out.println("No overdue rentals found.");
        }
    }

    // Helper method to display rental header
    private void displayRentalHeader() {
        System.out.println("=======================================================================================================================================");
        System.out.printf("%-8s | %-10s | %-15s | %-8s | %-12s | %-12s | %-12s | %-10s | %-12s | %-12s%n",
                "RentalID", "MemberID", "Customer", "VehicleID", "Brand", "Model", "Start Date", "Days", "Amount", "Status");
        System.out.println("=======================================================================================================================================");
    }

    // Helper method to display rental statistics
    private void displayRentalStatistics(ArrayList<Rental> memberRentals) {
        int totalRentals = memberRentals.size();
        int activeRentals = 0;
        int completedRentals = 0;
        double activeAmount = 0;
        double completedAmount = 0;

        for (Rental rental : memberRentals) {
            switch (rental.getStatus()) {
                case "ACTIVE":
                    activeRentals++;
                    activeAmount += rental.getTotalAmount();
                    break;
                case "COMPLETED":
                    completedRentals++;
                    completedAmount += rental.getTotalAmount();
                    break;
            }
        }

        double totalSpent = activeAmount + completedAmount;

        System.out.println("\n=== Rental Statistics ===");
        System.out.println("Total Rentals: " + totalRentals);
        System.out.println("Active Rentals: " + activeRentals);
        System.out.println("Completed Rentals: " + completedRentals);
        System.out.println("Active Rental Amount: RM" + String.format("%.2f", activeAmount));
        System.out.println("Completed Rental Amount: RM" + String.format("%.2f", completedAmount));
        System.out.println("Total Amount: RM" + String.format("%.2f", totalSpent));
    }

    // Helper method to get rental start date
    public LocalDate getRentalStartDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate today = LocalDate.now();

        while (true) {
            try {
                System.out.print("Enter start date (dd/MM/yyyy) [Today or later]: ");
                String dateStr = scanner.nextLine().trim();

                if (dateStr.isEmpty()) {
                    throw new IllegalArgumentException("Date cannot be empty!");
                }

                LocalDate date = LocalDate.parse(dateStr, formatter);

                if (date.isBefore(today)) {
                    throw new IllegalArgumentException("Start date cannot be in the past!");
                }

                return date;

            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid date format! Please use dd/MM/yyyy (e.g., 25/12/2024)");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    // Helper method to get rental end date
    private LocalDate getRentalEndDate(LocalDate startDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        while (true) {
            System.out.print("Enter end date (dd/MM/yyyy) [After start date]: ");
            String dateStr = scanner.nextLine().trim();

            try {
                LocalDate date = LocalDate.parse(dateStr, formatter);
                if (date.isBefore(startDate) || date.isEqual(startDate)) {
                    System.out.println("End date must be after start date!");
                    continue;
                }
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format! Please use dd/MM/yyyy");
            }
        }
    }

    // Helper method to display available vehicles
    private void displayAvailableVehicles() {
        System.out.printf("%-6s | %-10s | %-12s | %-11s | %-8s | %-12s | %-10s | %-20s\n",
                "ID", "Brand", "Model", "Price/Day", "Type", "Feature", "Status", "Description");
        System.out.println("-".repeat(120));

        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                v.displayInfo();
            }
        }
    }
    
    public void refreshMemberData() {
        this.members = TextFile.loadMember();
    }

    // Helper method to get count of available vehicles
    private int getAvailableVehiclesCount() {
        int count = 0;
        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    // Helper methods to find entities
    private Member findMemberById(String memberID) {
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(memberID)) {
                return member;
            }
        }
        return null;
    }

    private Vehicle findVehicleById(String vehicleID) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getVehicleID().equalsIgnoreCase(vehicleID)) {
                return vehicle;
            }
        }
        return null;
    }

    private Vehicle findAvailableVehicleById(String vehicleID) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getVehicleID().equalsIgnoreCase(vehicleID) && vehicle.isAvailable()) {
                return vehicle;
            }
        }
        return null;
    }

    private Rental findActiveRentalById(String rentalID, String memberID) {
        for (Rental rental : rentals) {
            if (rental.getRentalID().equalsIgnoreCase(rentalID)
                    && rental.getCustomerID().equalsIgnoreCase(memberID)
                    && rental.getStatus().equals("ACTIVE")) {
                return rental;
            }
        }
        return null;
    }

    private ArrayList<Rental> getRentalsByMember(String memberID) {
        ArrayList<Rental> memberRentals = new ArrayList<>();
        for (Rental rental : rentals) {
            if (rental.getCustomerID().equalsIgnoreCase(memberID)) {
                memberRentals.add(rental);
            }
        }
        return memberRentals;
    }

    private ArrayList<Rental> getActiveRentalsByMember(String memberID) {
        ArrayList<Rental> activeRentals = new ArrayList<>();
        for (Rental rental : rentals) {
            if (rental.getCustomerID().equalsIgnoreCase(memberID)
                    && rental.getStatus().equals("ACTIVE")) {
                activeRentals.add(rental);
            }
        }
        return activeRentals;
    }

    // Validation method (reused from your existing code)
    private int validation(int min, int max) {
        int option = -1;
        while (true) {
            try {
                System.out.print("Enter option (" + min + "-" + max + ") > ");
                option = Integer.parseInt(scanner.nextLine());

                if (option < min || option > max) {
                    throw new IllegalArgumentException("Input out of range! Please enter between " + min + " and " + max + ".");
                }
                break;

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        return option;
    }

    // Method to save rentals to file
    private void saveRentals() {
        TextFile.writeRentals(rentals);
    }

    // Rental menu for members
    public void rentalMenu(String memberID) {
        int option;
        do {
            refreshMemberData();
            
            System.out.println("\n=== Rental Management ===");
            System.out.println("1. Rent a Vehicle");
            System.out.println("2. Return a Vehicle");
            System.out.println("3. Back to Main Menu");

            option = validation(1, 4);

            switch (option) {
                case 1:
                    rentVehicle(memberID);
                    break;
                case 2:
                    returnVehicle(memberID);
                    break;
                case 3:
                    break;
            }
        } while (option != 3);
    }

    // Staff rental management menu
    public void staffRentalMenu() {
        int option;
        do {
            System.out.println("\n=== Staff Rental Management ===");
            System.out.println("1. View All Rentals");
            System.out.println("2. View Overdue Rentals");
            System.out.println("3. Search Rental by ID");
            System.out.println("4. Rental Reports");
            System.out.println("5. Back to Staff Menu");

            option = validation(1, 5);

            switch (option) {
                case 1:
                    displayAllRentals();
                    pressEnterToContinue();
                    break;
                case 2:
                    displayOverdueRentals();
                    pressEnterToContinue();
                    break;
                case 3:
                    searchRentalById();
                    break;
                case 4:
                    generateRentalReports();
                    break;
                case 5:
                    break;
            }
        } while (option != 5);
    }

    private void searchRentalById() {
        System.out.print("\nEnter Rental ID: ");
        String rentalID = scanner.nextLine().trim();

        for (Rental rental : rentals) {
            if (rental.getRentalID().equalsIgnoreCase(rentalID)) {
                System.out.println("\nRental Found:");
                System.out.println(rental.toString());
                pressEnterToContinue();
                return;
            }
        }

        System.out.println("\nRental not found!");
        pressEnterToContinue();
    }

    private void generateRentalReports() {
        System.out.println("\n=== Rental Reports ===");

        int totalRentals = rentals.size();
        int activeRentals = 0;
        int completedRentals = 0;
        int overdueRentals = 0;
        double totalRevenue = 0;

        for (Rental rental : rentals) {
            switch (rental.getStatus()) {
                case "ACTIVE":
                    activeRentals++;
                    if (rental.isOverdue()) {
                        overdueRentals++;
                    }
                    break;
                case "COMPLETED":
                    completedRentals++;
                    totalRevenue += rental.getTotalAmount();
                    break;
            }
        }

        System.out.println("Total Rentals: " + totalRentals);
        System.out.println("Active Rentals: " + activeRentals);
        System.out.println("Completed Rentals: " + completedRentals);
        System.out.println("Overdue Rentals: " + overdueRentals);
        System.out.println("Total Revenue: RM" + String.format("%.2f", totalRevenue));

        pressEnterToContinue();
    }

    private void pressEnterToContinue() {
        System.out.print("Press ENTER to continue...");
        scanner.nextLine();
    }
}
