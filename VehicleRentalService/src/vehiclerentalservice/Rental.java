package vehiclerentalservice;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Rental {
    private String rentalID;
    private String customerID;
    private String customerName;
    private String vehicleID;
    private String vehicleBrand;
    private String vehicleModel;
    private LocalDate startDate;
    private LocalDate endDate;
    private int days;
    private double dailyRate;
    private double totalAmount;
    private String status; // "ACTIVE", "COMPLETED", "CANCELLED"
    private LocalDate actualReturnDate;

    // Constructor for new rental
    public Rental(String rentalID, String customerID, String customerName, 
                  String vehicleID, String vehicleBrand, String vehicleModel,
                  LocalDate startDate, LocalDate endDate, double dailyRate) {
        this.rentalID = rentalID;
        this.customerID = customerID;
        this.customerName = customerName;
        this.vehicleID = vehicleID;
        this.vehicleBrand = vehicleBrand;
        this.vehicleModel = vehicleModel;
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        this.dailyRate = dailyRate;
        this.totalAmount = this.days * dailyRate;
        this.status = "ACTIVE";
        this.actualReturnDate = null;
    }

    // Constructor for loading from file (with all parameters)
    public Rental(String rentalID, String customerID, String customerName,
                  String vehicleID, String vehicleBrand, String vehicleModel,
                  LocalDate startDate, LocalDate endDate, int days,
                  double dailyRate, double totalAmount, String status,
                  LocalDate actualReturnDate) {
        this.rentalID = rentalID;
        this.customerID = customerID;
        this.customerName = customerName;
        this.vehicleID = vehicleID;
        this.vehicleBrand = vehicleBrand;
        this.vehicleModel = vehicleModel;
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = days;
        this.dailyRate = dailyRate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.actualReturnDate = actualReturnDate;
    }

    // Getters
    public String getRentalID() {
        return rentalID;
    }

    public String getCustomerID() {
        return customerID;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getVehicleID() {
        return vehicleID;
    }

    public String getVehicleBrand() {
        return vehicleBrand;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getDays() {
        return days;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    // Setters
    public void setStatus(String status) {
        this.status = status;
    }

    public void setActualReturnDate(LocalDate actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    // Method to complete rental (when vehicle is returned)
    public void completeRental() {
        this.status = "COMPLETED";
        this.actualReturnDate = LocalDate.now();
        
        // Calculate additional charges if returned late
        if (this.actualReturnDate.isAfter(this.endDate)) {
            long extraDays = ChronoUnit.DAYS.between(this.endDate, this.actualReturnDate);
            double lateFee = extraDays * this.dailyRate * 1.5; // 150% rate for late return
            this.totalAmount += lateFee;
        }
    }

    // Method to cancel rental
    public void cancelRental() {
        this.status = "CANCELLED";
        this.actualReturnDate = LocalDate.now();
    }

    // Method to display rental information
    public void displayRentalInfo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        System.out.printf("%-8s | %-10s | %-15s | %-8s | %-12s | %-12s | %-12s | %-10s | RM%-9.2f | %-12s%n",
                rentalID,
                customerID,
                customerName.length() > 15 ? customerName.substring(0, 12) + "..." : customerName,
                vehicleID,
                vehicleBrand.length() > 12 ? vehicleBrand.substring(0, 9) + "..." : vehicleBrand,
                vehicleModel.length() > 12 ? vehicleModel.substring(0, 9) + "..." : vehicleModel,
                startDate.format(formatter),
                days,
                totalAmount,
                status);
    }

    // Method to get rental details as string for file storage
    public String toFileString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return rentalID + "|" + customerID + "|" + customerName + "|" + 
               vehicleID + "|" + vehicleBrand + "|" + vehicleModel + "|" +
               startDate.format(formatter) + "|" + endDate.format(formatter) + "|" +
               days + "|" + dailyRate + "|" + totalAmount + "|" + status + "|" +
               (actualReturnDate != null ? actualReturnDate.format(formatter) : "null");
    }

    // Method to check if rental is overdue
    public boolean isOverdue() {
        return status.equals("ACTIVE") && LocalDate.now().isAfter(endDate);
    }

    // Method to get days remaining (negative if overdue)
    public long getDaysRemaining() {
        if (status.equals("ACTIVE")) {
            return ChronoUnit.DAYS.between(LocalDate.now(), endDate);
        }
        return 0;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return "Rental Details:\n" +
               "Rental ID: " + rentalID + "\n" +
               "Customer: " + customerName + " (ID: " + customerID + ")\n" +
               "Vehicle: " + vehicleBrand + " " + vehicleModel + " (ID: " + vehicleID + ")\n" +
               "Rental Period: " + startDate.format(formatter) + " to " + endDate.format(formatter) + "\n" +
               "Days: " + days + "\n" +
               "Daily Rate: RM" + String.format("%.2f", dailyRate) + "\n" +
               "Total Amount: RM" + String.format("%.2f", totalAmount) + "\n" +
               "Status: " + status + "\n" +
               "Actual Return Date: " + (actualReturnDate != null ? actualReturnDate.format(formatter) : "Not returned");
    }
}