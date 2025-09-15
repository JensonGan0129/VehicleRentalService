package vehiclerentalservice;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ManagePayment {

    private static Scanner sc = new Scanner(System.in);

    public static void paymentMenu() {
        while (true) {
            System.out.println("\n===== PAYMENT MANAGEMENT =====");
            System.out.println("1. View All Payments");
            System.out.println("2. View Monthly Top-Up Report");
            System.out.println("3. Refund Payment");
            System.out.println("4. View Refund History");
            System.out.println("0. Back to Staff Menu");
            System.out.print("\nChoose option: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    viewAllPayments();
                    break;
                case "2":
                    viewMonthlyTopUpReport();
                    break;
                case "3":
                    refundPayment();
                    break;
                case "4":
                    viewRefundHistory();
                    break;
                case "0":  // FIXED: Changed from case "5" to case "0"
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }

        }

    }

    // ========== VIEW ALL PAYMENTS ==========
    private static void viewAllPayments() {
        List<Payment> payments = TextFile.loadPayment();
        if (payments.isEmpty()) {
            System.out.println("No payment records found.");
            return;
        }

        System.out.println("\n===== ALL PAYMENTS =====");
        System.out.printf("%-8s | %-10s | %-8s | %-12s | %-20s | %-20s%n",
                "PaymentID", "MemberID", "Type", "Amount", "Method", "DateTime");
        System.out.println("=" + "=".repeat(90));

        for (Payment p : payments) {
            System.out.printf("%-8s | %-10s | %-8s | RM%-10.2f | %-20s | %-20s%n",
                    p.getPaymentId(), p.getMemberId(), p.getType(),
                    p.getAmount(), p.getMethod(), p.getDateTime());

        }
        System.out.println("Press <ENTER> to back...");
        sc.nextLine();
    }

    // ========== MONTHLY TOP-UP REPORT ==========
    private static void viewMonthlyTopUpReport() {
        List<Payment> payments = TextFile.loadPayment();
        if (payments.isEmpty()) {
            System.out.println("No payment records found.");
            return;
        }

        System.out.print("Enter month and year (MM/yyyy): ");
        String input = sc.nextLine().trim();

        double totalCollected = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        for (Payment p : payments) {
            if (p.getType().equalsIgnoreCase("TopUp")) {
                try {
                    LocalDateTime dt = LocalDateTime.parse(p.getDateTime(), formatter);
                    String monthYear = String.format("%02d/%d", dt.getMonthValue(), dt.getYear());
                    if (monthYear.equals(input)) {
                        totalCollected += p.getAmount();
                    }
                } catch (Exception e) {
                    System.out.println("Error parsing date for PaymentID: " + p.getPaymentId());
                }
            }
        }

        System.out.printf("Total Top-Up collected in %s: RM %.2f%n", input, totalCollected);
    }

    // ========== REFUND PAYMENT ==========
    private static void refundPayment() {
        List<Payment> payments = TextFile.loadPayment();
        if (payments.isEmpty()) {
            System.out.println("No payment records found.");
            return;
        }

        System.out.print("Enter Payment ID to refund: ");
        String pid = sc.nextLine().trim();

        Payment target = null;
        for (Payment p : payments) {
            if (p.getPaymentId().equalsIgnoreCase(pid)) {
                target = p;
                break;
            }
        }

        if (target == null) {
            System.out.println("Payment ID not found.");
            return;
        }

        // Rule: Only Deduct Balance payments are refundable
        if (!target.getMethod().equalsIgnoreCase("Deduct Balance")) {
            System.out.println("This payment cannot be refunded. Only 'Deduct Balance' payments are refundable.");
            return;
        }

        // Process refund
        double refundAmount = target.getAmount();
        String refundId = generateNextPaymentId();
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        // refund stored as negative transaction
        Payment refund = new Payment(refundId, target.getMemberId(), "Refund", -refundAmount, "Refund", dateTime);
        TextFile.appendPayment(refund);

        // return money to member balance
        double currentBalance = Report.getMemberBalance(target.getMemberId());
        double newBalance = currentBalance + refundAmount;
        Report.updateMemberBalance(target.getMemberId(), newBalance);

        System.out.println("========================");
        System.out.println("\nRefund successful!");
        System.out.println("Refund ID: " + refundId);
        System.out.printf("Refund Amount: RM %.2f%n", refundAmount);
        System.out.printf("New Balance for %s: RM %.2f%n", target.getMemberId(), newBalance);
    }

    // ========== REFUND HISTORY ==========
    private static void viewRefundHistory() {
        List<Payment> payments = TextFile.loadPayment();
        if (payments.isEmpty()) {
            System.out.println("No payment records found.");
            return;
        }

        System.out.println("\n===== REFUND HISTORY =====");
        System.out.printf("%-8s | %-10s | %-8s | %-12s | %-20s | %-20s%n",
                "PaymentID", "MemberID", "Type", "Amount", "Method", "DateTime");
        System.out.println("=" + "=".repeat(90));

        for (Payment p : payments) {
            if (p.getType().equalsIgnoreCase("Refund")) {
                System.out.printf("%-8s | %-10s | %-8s | RM%-10.2f | %-20s | %-20s%n",
                        p.getPaymentId(), p.getMemberId(), p.getType(),
                        p.getAmount(), p.getMethod(), p.getDateTime());
            }
        }
    }

    // ========== ID GENERATOR ==========
    private static String generateNextPaymentId() {
        List<Payment> payments = TextFile.loadPayment();
        int maxId = 0;
        for (Payment p : payments) {
            try {
                int num = Integer.parseInt(p.getPaymentId().substring(1));
                if (num > maxId) {
                    maxId = num;
                }
            } catch (Exception e) {
                // ignore invalid IDs
            }
        }
        return String.format("P%04d", maxId + 1);
    }
}
