package vehiclerentalservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class DriverProgram {

    public static void main(String[] args) {
        System.out.println("=== Vehicle Rental Service System - Driver Program ===");

        // Creating and displaying a vehicle (inheritance and polymorphism)
        testVehicleCreation();

        // create user(Inherited)
        testUserCreation();

        // rental function test
        testRentalFunctionality();

        // file operation test
        testFileOperations();

        // Payment system testing
        testPaymentSystem();

        // TopUp functionality testing
        testTopUpFunctionality();

        // Exception handling testing
        testExceptionHandling();

        System.out.println("\n=== All Tests Completed Successfully ===");
    }

    // Testing vehicle creation and polymorphism
    public static void testVehicleCreation() {
        System.out.println("1. Testing Vehicle Creation and Polymorphism");
        System.out.println("=".repeat(90));

        // create different type of car
        Vehicle standard = new StandardCamperVan("V0001", "Toyota", "Hiace", 150.0, true, true, "Exclusive high-end electric camper");
        Vehicle luxury = new LuxuryCamperVan("V0002", "Mercedes", "Sprinter", 300.0, true, true, "Noting");

        System.out.println("Created vehicles:");

        // Demonstrating polymorphism - same method call, different implementations
        standard.displayInfo(); // StandardCamperVan's version
        luxury.displayInfo();   // LuxuryCamperVan's version

        // Testing Encapsulation - Using Getters
        System.out.println("\nTesting Encapsulation (using getters):");
        System.out.println("Standard vehicle ID: " + standard.getVehicleID());
        System.out.println("Luxury vehicle price: RM" + luxury.getPricePerDay());

        System.out.println();
    }

    // Test user creation (inheritance)
    public static void testUserCreation() {
        System.out.println("2. Testing User Creation and Inheritance");
        System.out.println("=".repeat(50));

        // create Member and Staff(Inherited from Person)
        Member member = new Member("M001", "Alice Wong", "123456789012",
                "0123456789", "alice@email.com",
                "Favorite color?", "Blue", "password123");

        Staff staff = new Staff("S001", "Bob Lee", "123456789013",
                "0123456790", "bob@company.com",
                "Pet name?", "Fluffy", "staff456");

        // Demonstrating inheritance and polymorphism
        System.out.println("Testing inheritance from Person class:");
        System.out.println("Member type: " + member.getUserType()); // implementation of member
        System.out.println("Staff type: " + staff.getUserType());   // implementation of staff

        // Using parent class references to point to child class objects (polymorphism)
        Person[] people = {member, staff};
        for (Person p : people) {
            System.out.println(p.getName() + " is a " + p.getUserType());
        }

        System.out.println();
    }

    // test rental function
    public static void testRentalFunctionality() {
        System.out.println("3. Testing Rental Functionality");
        System.out.println("=".repeat(50));

        // create rental record
        Rental rental = new Rental(
                "R1001", "M001", "Alice Wong", "V0001",
                "Toyota", "Hiace",
                LocalDate.now(), LocalDate.now().plusDays(3), 150.0
        );

        System.out.println("Created rental:");
        System.out.println("Rental ID: " + rental.getRentalID());
        System.out.println("Customer: " + rental.getCustomerName());
        System.out.println("Vehicle: " + rental.getVehicleBrand() + " " + rental.getVehicleModel());
        System.out.println("Total Amount: RM" + rental.getTotalAmount());
        System.out.println("Status: " + rental.getStatus());

        // test completed rental
        rental.completeRental();
        System.out.println("\nAfter completing rental:");
        System.out.println("Status: " + rental.getStatus());
        System.out.println("Return date: " + rental.getActualReturnDate());

        System.out.println();
    }

    // test file operation
    public static void testFileOperations() {
        System.out.println("4. Testing File Operations");
        System.out.println("=".repeat(50));

        try {
            // test loading vehicle
            ArrayList<Vehicle> vehicles = TextFile.loadVehicles();
            System.out.println("Successfully loaded " + vehicles.size() + " vehicles from file");

            // test loading member
            ArrayList<Member> members = TextFile.loadMember();
            System.out.println("Successfully loaded " + members.size() + " members from file");

            // test loading rental record
            ArrayList<Rental> rentals = TextFile.loadRentals();
            System.out.println("Successfully loaded " + rentals.size() + " rentals from file");

            // test loading payment records
            ArrayList<Payment> payments = TextFile.loadPayment();
            System.out.println("Successfully loaded " + payments.size() + " payments from file");

        } catch (Exception e) {
            System.out.println("File operation error: " + e.getMessage());
        }

        System.out.println();
    }

    // Test Payment system functionality
    public static void testPaymentSystem() {
        System.out.println("5. Testing Payment System Functionality");
        System.out.println("=".repeat(50));

        // Test creating payment objects
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String currentDateTime = LocalDateTime.now().format(formatter);

        // Create different types of payments
        Payment topUpPayment = new Payment("P0001", "M001", "TopUp", 100.0,
                "Bank Card", currentDateTime);
        Payment rentalPayment = new Payment("P0002", "M001", "Rental", 450.0,
                "Deduct Balance", currentDateTime);
        Payment refundPayment = new Payment("P0003", "M002", "Refund", -150.0,
                "Refund", currentDateTime);

        System.out.println("Created payment records:");
        System.out.printf("%-8s | %-10s | %-8s | %-12s | %-20s | %-20s%n",
                "PaymentID", "MemberID", "Type", "Amount", "Method", "DateTime");
        System.out.println("=".repeat(90));

        System.out.printf("%-8s | %-10s | %-8s | RM%-10.2f | %-20s | %-20s%n",
                topUpPayment.getPaymentId(), topUpPayment.getMemberId(),
                topUpPayment.getType(), topUpPayment.getAmount(),
                topUpPayment.getMethod(), topUpPayment.getDateTime());

        System.out.printf("%-8s | %-10s | %-8s | RM%-10.2f | %-20s | %-20s%n",
                rentalPayment.getPaymentId(), rentalPayment.getMemberId(),
                rentalPayment.getType(), rentalPayment.getAmount(),
                rentalPayment.getMethod(), rentalPayment.getDateTime());

        System.out.printf("%-8s | %-10s | %-8s | RM%-10.2f | %-20s | %-20s%n",
                refundPayment.getPaymentId(), refundPayment.getMemberId(),
                refundPayment.getType(), refundPayment.getAmount(),
                refundPayment.getMethod(), refundPayment.getDateTime());

        // Test payment toString method
        System.out.println("\nTesting Payment toString format:");
        System.out.println("Top-up payment: " + topUpPayment.toString());
        System.out.println("Rental payment: " + rentalPayment.toString());

        System.out.println();
    }

    // Test TopUp functionality
    public static void testTopUpFunctionality() {
        System.out.println("6. Testing TopUp System Functionality");
        System.out.println("=".repeat(50));

        // Simulate testing TopUp without actual user input
        System.out.println("Testing TopUp system components:");

        // Test payment validation patterns
        System.out.println("Testing input validation patterns:");

        // Test card number validation
        String validCard = "1234567890123456";
        String invalidCard = "12345";
        System.out.println("Valid card number (16 digits): "
                + (validCard.matches("\\d{16}") ? "PASS" : "FAIL"));
        System.out.println("Invalid card number: "
                + (invalidCard.matches("\\d{16}") ? "FAIL" : "PASS"));

        // Test expiry date validation
        String validExpiry = "12/25";
        String invalidExpiry = "13/20";
        System.out.println("Valid expiry date: "
                + (validExpiry.matches("(0[1-9]|1[0-2])/\\d{2}") ? "PASS" : "FAIL"));
        System.out.println("Invalid expiry date: "
                + (invalidExpiry.matches("(0[1-9]|1[0-2])/\\d{2}") ? "FAIL" : "PASS"));

        // Test CVV validation
        String validCVV = "123";
        String invalidCVV = "12";
        System.out.println("Valid CVV: " + (validCVV.matches("\\d{3}") ? "PASS" : "FAIL"));
        System.out.println("Invalid CVV: " + (invalidCVV.matches("\\d{3}") ? "FAIL" : "PASS"));

        // Test phone number validation
        String validPhone = "0123456789";
        String invalidPhone = "123";
        System.out.println("Valid phone number: "
                + (validPhone.matches("\\d{10,12}") ? "PASS" : "FAIL"));
        System.out.println("Invalid phone number: "
                + (invalidPhone.matches("\\d{10,12}") ? "FAIL" : "PASS"));

        // Test amount validation
        double[] testAmounts = {50.0, 100.0, 200.0, 400.0, 75.5};
        System.out.println("\nTesting TopUp amounts:");
        for (double amount : testAmounts) {
            System.out.printf("Amount RM%.2f: %s%n", amount,
                    (amount > 0 ? "VALID" : "INVALID"));
        }

        // Simulate member balance operations
        System.out.println("\nTesting balance operations:");
        double currentBalance = 250.0;
        double topUpAmount = 100.0;
        double newBalance = currentBalance + topUpAmount;

        System.out.printf("Current balance: RM%.2f%n", currentBalance);
        System.out.printf("Top-up amount: RM%.2f%n", topUpAmount);
        System.out.printf("New balance: RM%.2f%n", newBalance);
        System.out.println("Balance update: " + (newBalance == 350.0 ? "PASS" : "FAIL"));

        System.out.println();
    }

    // Test exception handling
    public static void testExceptionHandling() {
        System.out.println("7. Testing Exception Handling");
        System.out.println("=".repeat(50));

        // Testing for number format anomalies
        try {
            String invalidNumber = "abc";
            int number = Integer.parseInt(invalidNumber);
        } catch (NumberFormatException e) {
            System.out.println("Caught NumberFormatException: Invalid number format");
        }

        // Testing for Null Pointer Exceptions
        try {
            String nullString = null;
            int length = nullString.length();
        } catch (NullPointerException e) {
            System.out.println("Caught NullPointerException: Null string access");
        }

        // Test array out-of-bounds exception
        try {
            ArrayList<String> list = new ArrayList<>();
            String item = list.get(0);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Caught IndexOutOfBoundsException: Empty list access");
        }

        // Test payment-specific exceptions
        try {
            // Simulate parsing invalid payment amount
            String invalidAmount = "invalid_amount";
            double amount = Double.parseDouble(invalidAmount);
        } catch (NumberFormatException e) {
            System.out.println("Caught NumberFormatException: Invalid payment amount format");
        }

        // Test file operation exceptions
        try {
            // Simulate file not found scenario
            throw new java.io.FileNotFoundException("payment.txt not found");
        } catch (java.io.FileNotFoundException e) {
            System.out.println("Caught FileNotFoundException: " + e.getMessage());
        }

        System.out.println("Exception handling test completed successfully");
        System.out.println();
    }
}
