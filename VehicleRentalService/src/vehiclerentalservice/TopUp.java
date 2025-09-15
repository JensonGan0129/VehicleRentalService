package vehiclerentalservice;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.time.Year;

public class TopUp {

    public static void startTopUp(String memberId) {
        Scanner sc = new Scanner(System.in);
        double amount = 0;

        try {
            // Step 1: Select top-up amount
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

            // Step 2: Select payment method
            String paymentDetails = "";
            while (true) {
                System.out.println("\n===== PAYMENT METHOD =====");
                System.out.println("1. Bank Card");
                System.out.println("2. E-Wallet");
                System.out.print("Choose option: ");

                int method;
                try {
                    method = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter 1 or 2.");
                    continue;
                }

                if (method == 1) {
                    // Bank card details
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

                    // Compare years only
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

                    paymentDetails = "Bank Card (" + card + ")";
                    break;

                } else if (method == 2) {
                    // E-wallet phone number
                    System.out.print("Enter Phone Number (10-12 digits): ");
                    String phone = sc.nextLine().trim();
                    if (!phone.matches("\\d{10,12}")) {
                        System.out.println("Invalid phone number.");
                        continue;
                    }

                    paymentDetails = "E-Wallet (" + phone + ")";
                    break;

                } else {
                    System.out.println("Invalid option. Please choose 1 or 2.");
                }
            }

            // Step 3: Load all members and update the specific member's balance
            ArrayList<Member> members = TextFile.loadMember();
            boolean found = false;
            double newBalance = 0;

            for (Member member : members) {
                if (member.getMemberId().trim().equalsIgnoreCase(memberId.trim())) {
                    found = true;
                    double currentBalance = member.getBalance();
                    newBalance = currentBalance + amount;
                    member.setBalance(newBalance);
                    
                    System.out.println("Member found: " + member.getName());
                    System.out.println("Current Balance: RM" + String.format("%.2f", currentBalance));
                    System.out.println("Top-up Amount: RM" + String.format("%.2f", amount));
                    System.out.println("New Balance: RM" + String.format("%.2f", newBalance));
                    break;
                }
            }

            if (!found) {
                System.out.println("Member ID not found: " + memberId);
                return;
            }

            // Step 4: Save all members back to file
            TextFile.writeMember(members);

            // Step 5: Record the top-up in payment.txt
            try {
                File paymentFile = new File("payment.txt");
                int nextId = 1;

                if (paymentFile.exists()) {
                    List<String> allLines = java.nio.file.Files.readAllLines(paymentFile.toPath());
                    // find last non-empty line from the end
                    for (int i = allLines.size() - 1; i >= 0; i--) {
                        String lastLine = allLines.get(i).trim();
                        if (lastLine.isEmpty()) continue;
                        String[] parts = lastLine.split("\\|");
                        if (parts.length > 0 && parts[0].startsWith("P")) {
                            try {
                                int lastNumber = Integer.parseInt(parts[0].substring(1));
                                nextId = lastNumber + 1;
                            } catch (NumberFormatException ex) {
                                // ignore, keep nextId = 1
                            }
                        }
                        break;
                    }
                }

                String paymentId = String.format("P%04d", nextId);
                String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

                // create payment object and save 
                Payment payment = new Payment(paymentId, memberId.trim(), "TopUp", amount, paymentDetails, dateTime);
                TextFile.appendPayment(payment);

                System.out.println("Payment record saved with ID: " + paymentId);

            } catch (IOException e) {
                System.out.println("Error generating/saving payment record: " + e.getMessage());
            }

            // Step 6: Show success
            System.out.println("\nTop-Up Successful!");
            System.out.println("Amount: RM" + String.format("%.2f", amount));
            System.out.println("Payment Method: " + paymentDetails);
            System.out.println("New Balance: RM" + String.format("%.2f", newBalance));
            
        } catch (Exception e) {
            System.out.println("Error processing top-up: " + e.getMessage());
            e.printStackTrace();
        }
    }
}