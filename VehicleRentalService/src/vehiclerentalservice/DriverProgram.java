package vehiclerentalservice;

import java.time.LocalDate;
import java.util.ArrayList;

public class DriverProgram {

    public static void main(String[] args) {
        System.out.println("=== Vehicle Rental Service System - Driver Program ===");

        // Creating and displaying a vehicle (inheritance and polymorphism)
        testVehicleCreation();

        // craete user(Inherited)
        testUserCreation();

        // rental function test
        testRentalFunctionality();

        // file operation test
        testFileOperations();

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

        // crearte Member and Staff(Inherited from Person)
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

        } catch (Exception e) {
            System.out.println("File operation error: " + e.getMessage());
        }

        System.out.println();
    }

    // Test exception handling
    public static void testExceptionHandling() {
        System.out.println("5. Testing Exception Handling");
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

        System.out.println("Exception handling test completed successfully");
        System.out.println();
    }
}
