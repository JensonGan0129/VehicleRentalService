package vehiclerentalservice;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Report {

    private static Scanner sc = new Scanner(System.in);
    private static int rentalCounter = 1001; // Starting rental ID

    public static void generateReport(Member currentMember, Vehicle selectedVehicle, int days, double ratePerDay,
                                      LocalDate startDate, LocalDate endDate) {

        double totalAmount = days * ratePerDay;
        double discount = 0.0;

        if (days > 7) {
            discount = totalAmount * 0.10;
            totalAmount -= discount;
        }

        // Load member balance from file
        double balance = getMemberBalance(currentMember.getMemberId());

        boolean paid = false;
        while (!paid) {
            System.out.println("\n===== PAYMENT DETAILS =====");
            System.out.printf("Rental Days : %d%n", days);
            System.out.printf("Daily Rate  : RM %.2f%n", ratePerDay);
            System.out.printf("Discount    : -RM %.2f%n", discount);
            System.out.printf("Total Amount: RM %.2f%n", totalAmount);
            System.out.printf("Current Balance: RM %.2f%n", balance);

            if (balance < totalAmount) {
                System.out.println("\n Insufficient balance!");
                balance = topUpBalance(currentMember.getMemberId(), balance); // update and return new balance
            } else {
                // Ask user to confirm payment
                System.out.print("\nConfirm payment? (1 = Yes, 0 = No): ");
                int confirm = validation(0, 1);

                if (confirm == 1) {
                    balance -= totalAmount;

                    // Save rental record with ACTIVE status (FIXED)
                    saveRental(currentMember, selectedVehicle, startDate, endDate, days, ratePerDay, totalAmount);

                    // Save rental payment into payment.txt
                    savePayment(currentMember.getMemberId(), "Rental", totalAmount, "Deduct Balance");

                    // Update vehicle availability to false (rented)
                    updateVehicleAvailability(selectedVehicle.getVehicleID(), false);

                    // Update member balance in file
                    updateMemberBalance(currentMember.getMemberId(), balance);

                    // Show receipt
                    printReceipt(currentMember, selectedVehicle, days, ratePerDay, discount, totalAmount, balance, startDate, endDate);

                    paid = true;

                    System.out.print("\nPress <Enter> to return back...");
                    sc.nextLine();

                } else {
                    System.out.println("Payment cancelled. Returning home...");
                    return; // Changed from VehicleRentalService.main(null);
                }
            }
        }
    }

    //RECEIPT 
    private static void printReceipt(Member member, Vehicle vehicle, int days, double rate, double discount,
                                     double total, double remainingBalance, LocalDate startDate, LocalDate endDate) {
        System.out.println("\n\n========== VEHICLE RENTAL INVOICE ==========");
        System.out.printf("Customer     : %s%n", member.getName());
        System.out.printf("Member ID    : %s%n", member.getMemberId());
        System.out.printf("Vehicle      : %s %s (%s)%n", vehicle.getBrand(), vehicle.getModel(), vehicle.getVehicleID());
        System.out.printf("Rental Period: %s to %s%n",
                startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                endDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        System.out.printf("Rental Days  : %d%n", days);
        System.out.printf("Daily Rate   : RM %.2f%n", rate);
        System.out.printf("Discount     : -RM %.2f%n", discount);
        System.out.printf("Total Amount : RM %.2f%n", total);
        System.out.printf("Paid Amount  : RM %.2f%n", total);
        System.out.printf("Remaining Bal: RM %.2f%n", remainingBalance);
        System.out.printf("Date/Time    : %s%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        System.out.println("===========================================");
    }

    // RENTAL SAVE - FIXED: Generate proper rental ID and save as ACTIVE
    private static void saveRental(Member member, Vehicle vehicle, LocalDate start, LocalDate end,
                               int days, double rate, double total) {
    try (BufferedWriter bw = new BufferedWriter(new FileWriter("rentals.txt", true))) {
       
        String rentalId = "R" + String.format("%04d", 1001 + new Random().nextInt(9000));
        
      
        String line = rentalId + "|" + member.getMemberId() + "|" + member.getName() + "|" +
                vehicle.getVehicleID() + "|" + vehicle.getBrand() + "|" + vehicle.getModel() + "|" +
                start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "|" +
                end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "|" +
                days + "|" + rate + "|" + total + "|ACTIVE|null";  
        
        bw.write(line);
        bw.newLine();
        System.out.println("Rental saved as ACTIVE"); 
    } catch (IOException e) {
        System.out.println("Error saving rental: " + e.getMessage());
    }
}

    // VEHICLE UPDATE
    private static void updateVehicleAvailability(String vehicleID, boolean available) {
        File file = new File("vehicles.txt");
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] f = line.split("\\|");
                if (f[0].equals(vehicleID)) {
                    f[6] = String.valueOf(available); // availability field is at index 6
                    line = String.join("|", f);
                }
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading vehicles.txt: " + e.getMessage());
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing vehicles.txt: " + e.getMessage());
        }
    }

    // MEMBER BALANCE
    public static double getMemberBalance(String memberId) {   
        File file = new File("member.txt");
        double balance = 0.0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] fields = line.split("\\|");
                if (fields[0].equalsIgnoreCase(memberId)) {
                    // Check if there's a balance field (index 9 or last field)
                    if (fields.length >= 10) {
                        try {
                            balance = Double.parseDouble(fields[9].trim());
                        } catch (NumberFormatException e) {
                            balance = 0.0;
                        }
                    }
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading member.txt: " + e.getMessage());
        }

        return balance;
    }

    public static void updateMemberBalance(String memberId, double newBalance) {   
    File file = new File("member.txt");
    List<String> lines = new ArrayList<>();
    boolean memberFound = false;

    try (BufferedReader br = new BufferedReader(new FileReader(file))) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] fields = line.split("\\|");
            if (fields[0].equalsIgnoreCase(memberId)) {
                memberFound = true;
                
                // Ensure we have exactly 10 fields with balance at index 9
                String[] newFields = new String[10];
                
                // Copy existing fields
                for (int i = 0; i < Math.min(fields.length, 9); i++) {
                    newFields[i] = fields[i];
                }
                
                // Fill any missing fields with empty strings
                for (int i = fields.length; i < 9; i++) {
                    newFields[i] = "";
                }
                
                // Set the balance field
                newFields[9] = String.valueOf(newBalance);
                
                line = String.join("|", newFields);
            }
            lines.add(line);
        }
    } catch (IOException e) {
        System.out.println("Error reading member.txt: " + e.getMessage());
        return;
    }

    if (!memberFound) {
        System.out.println("Member " + memberId + " not found in member.txt");
        return;
    }

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
        for (String l : lines) {
            bw.write(l);
            bw.newLine();
        }
    } catch (IOException e) {
        System.out.println("Error writing member.txt: " + e.getMessage());
    }
}

    // TOP-UP 
    private static double topUpBalance(String memberId, double currentBalance) {
        double amount = 0;
        String methodName = ""; 
        
        while (true) {
            System.out.println("\n===== TOP-UP MENU =====");
            System.out.println("1. RM50");
            System.out.println("2. RM100");
            System.out.println("3. RM200");
            System.out.println("4. RM400");
            System.out.println("5. Enter custom amount");
            System.out.print("\nChoose option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1: amount = 50; break;
                case 2: amount = 100; break;
                case 3: amount = 200; break;
                case 4: amount = 400; break;
                case 5:
                    System.out.print("Enter custom amount (RM): ");
                    try {
                        amount = Double.parseDouble(sc.nextLine());
                        if (amount <= 0) {
                            System.out.println("Amount must be greater than 0.");
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number. Try again.");
                        continue;
                    }
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
                    continue;
            }
            break;
        }

        // payment method
        while (true) {
            System.out.println("\n===== PAYMENT METHOD =====");
            System.out.println("1. Bank Card");
            System.out.println("2. E-Wallet");
            System.out.print("\nChoose an option: ");

            int method;
            try {
                method = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter 1 or 2.");
                continue;
            }

            if (method == 1) {
                methodName = "Bank Card";
                System.out.print("Enter Bank Card Number (16 digits): ");
                String card = sc.nextLine().trim();
                if (!card.matches("\\d{16}")) {
                    System.out.println("Invalid card number.");
                    continue;
                }
                System.out.print("Enter Expiry Date (MM/YY): ");
                String expiry = sc.nextLine().trim();
                if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                    System.out.println("Invalid expiry date.");
                    continue;
                }
                int inputYear = Integer.parseInt(expiry.substring(3));
                int fullInputYear = 2000 + inputYear;

                int currentYear = Year.now().getValue();

                if (fullInputYear < currentYear) {
                    System.out.println("Expiry year cannot be earlier than the current year.");
                    continue;
                }
                System.out.print("Enter CVV (3 digits): ");
                String cvv = sc.nextLine().trim();
                if (!cvv.matches("\\d{3}")) {
                    System.out.println("Invalid CVV.");
                    continue;
                }
                break;
            } else if (method == 2) {
                methodName = "E-Wallet";
                System.out.print("Enter Phone Number (10-12 digits): ");
                String phone = sc.nextLine().trim();
                if (!phone.matches("\\d{10,12}")) {
                    System.out.println("Invalid phone number.");
                    continue;
                }
                break;
            } else {
                System.out.println("Invalid option. Please choose 1 or 2.");
                continue;
            }
        }
        
        double newBalance = currentBalance + amount;
        updateMemberBalance(memberId, newBalance);

        // Save top-up record
        savePayment(memberId, "TopUp", amount, methodName);

        System.out.println("\n Top-Up Successful!");
        System.out.printf("Amount Added: RM %.2f%n", amount);
        System.out.printf("New Balance : RM %.2f%n", newBalance);

        return newBalance;
    }

    // SAVE PAYMENT 
    private static void savePayment(String memberId, String type, double amount, String method) {
        File file = new File("payment.txt");
        int nextId = 1;

        try {
            // Find next Payment ID
            if (file.exists()) {
                List<String> allLines = java.nio.file.Files.readAllLines(file.toPath());
                for (int i = allLines.size() - 1; i >= 0; i--) {
                    String lastLine = allLines.get(i).trim();
                    if (lastLine.isEmpty()) continue;
                    String[] parts = lastLine.split("\\|");
                    if (parts.length > 0 && parts[0].startsWith("P")) {
                        try {
                            int lastNum = Integer.parseInt(parts[0].substring(1));
                            nextId = lastNum + 1;
                        } catch (NumberFormatException ignored) {}
                    }
                    break;
                }
            }

            String paymentId = String.format("P%04d", nextId);
            String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

            String safeMethod = method;
            if (method != null && method.startsWith("Bank Card")) {
                String[] parts = method.split(":");
                if (parts.length == 2) {
                    String cardNum = parts[1].trim();
                    if (cardNum.length() >= 4) {
                        String last4 = cardNum.substring(cardNum.length() - 4);
                        safeMethod = "Bank Card: ************" + last4;
                    }
                }
            }

            String record = paymentId + "|" + memberId + "|" + type + "|" + amount + "|" + safeMethod + "|" + dateTime;

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(record);
                bw.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving payment record: " + e.getMessage());
        }
    }

    // VALIDATION 
    private static int validation(int min, int max) {
        while (true) {
            try {
                int input = Integer.parseInt(sc.nextLine());
                if (input >= min && input <= max) {
                    return input;
                }
                System.out.print(" Invalid input, try again: ");
            } catch (NumberFormatException e) {
                System.out.print(" Invalid input, try again: ");
            }
        }
    }
}