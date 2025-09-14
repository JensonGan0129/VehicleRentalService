package vehiclerentalservice;

import java.util.ArrayList;
import java.util.Scanner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ManageStaff {

    private ArrayList<Staff> staff = new ArrayList<>();
    private ArrayList<Member> member = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);

    public ManageStaff() {
        staff = TextFile.loadStaff();
        member = TextFile.loadMember();
    }

    public int staffLogin() {
        String id, pass;

        System.out.println("Login");
        System.out.println("=====");
        System.out.print("Enter your id : ");
        id = scanner.nextLine();
        System.out.print("Enter your password : ");
        pass = scanner.nextLine();

        for (int i = 0; i < staff.size(); i++) {
            if (id.equals(staff.get(i).getStaffId()) && pass.equals(staff.get(i).getPassword())) {
                System.out.println("Login Successful!!");
                return i;
            }
        }

        return -1;
    }

    public int staffReg() {
        String id, name, ic, phoneNo, email, ques, answer, pass;

        System.out.println("\nRegister\n========");

        // 1) id can't be repeat
        while (true) {
            System.out.print("Id: ");
            id = scanner.nextLine().trim();
            if (id.isEmpty()) {
                System.out.println("ID cannot be empty.");
                continue;
            }
            boolean exists = false;
            for (Staff s : staff) {
                if (s.getStaffId().equals(id)) {
                    exists = true;
                    break;
                }
            }
            if (exists) {
                System.out.println("This ID already exists. Please enter another ID.");
            } else {
                break; // can use
            }
        }

        System.out.print("Name: ");
        name = scanner.nextLine().trim();

        // ic must have 12 charaters
        while (true) {
            System.out.print("Enter Your IC (12 digits): ");
            ic = scanner.nextLine().trim();
            if (ic.matches("\\d{12}")) {
                break;
            } else {
                System.out.println("Invalid IC. It must be exactly 12 digits.");
            }
        }

        // 4) phone number 10/11/12 digit
        while (true) {
            System.out.print("Enter Your Phone Number (10/11/12 digits): ");
            phoneNo = scanner.nextLine().trim();
            if (phoneNo.matches("\\d{10}|\\d{11}|\\d{12}")) {
                break;
            } else {
                System.out.println("Invalid phone number. Digits only, length must be 10, 11 or 12.");
            }
        }

        // 5) Email must be have @ and .com
        while (true) {
            System.out.print("Enter Your Email: ");
            email = scanner.nextLine().trim();
            if (email.matches("^[^@\\s]+@[^@\\s]+\\.com$")) {
                break;
            } else {
                System.out.println("Invalid email. Must be like 'name@domain.com'.");
            }
        }

        System.out.print("Question (Forgot Password): ");
        ques = scanner.nextLine().trim();

        System.out.print("Answer: ");
        answer = scanner.nextLine().trim();

        // password at leat 7 charaters
        while (true) {
            System.out.print("Set Your Password (min 7 chars): ");
            pass = scanner.nextLine();
            if (pass.length() >= 7) {
                break;
            } else {
                System.out.println("Password must be at least 7 characters long.");
            }
        }

        Staff temp = new Staff(id, name, ic, phoneNo, email, ques, answer, pass);
        staff.add(temp);

        System.out.println("Register Successful, Login Now!\n");
        return staff.size() - 1;
    }

    public int staffForgotPassword() {
        String temp, answer;
        System.out.println("\nForgot Password\n===============");
        System.out.print("Enter your ID : ");
        temp = scanner.nextLine();

        for (int i = 0; i < staff.size(); i++) {
            if (staff.get(i).getStaffId().equals(temp)) {
                System.out.println(staff.get(i).getQuestion());
                System.out.print("Answer : ");
                answer = scanner.nextLine();

                if (staff.get(i).getAnswer().equals(answer)) {
                    System.out.print("Enter new password : ");
                    temp = scanner.nextLine();
                    staff.get(i).setPassword(temp);
                    System.out.println("Change successful!");
                    return i; // successful change
                } else {
                    System.out.println("Wrong answer!");
                    return -1; // answer wrong
                }
            }
        }

        System.out.println("ID not found!");
        return -1;
    }

    public int deleteAccount(int loginId) {
        System.out.println("Sure to Delete Account (1 = yes, 0 = no) : ");
        int option = validation(0, 1);
        if (option == 1) {
            if (loginId >= 0 && loginId < staff.size()) {
                staff.remove(loginId);
                System.out.println("Account deleted successfully.");
                return -1;
            } else {
                System.out.println("Invalid account ID.");
                return loginId;
            }
        }
        System.out.println("Account deletion cancelled.");
        return loginId;
    }

    public int staffDetail(int loginId) {
        int option, x;
        String data;
        System.out.println("\nMember Detail\n=============");
        System.out.println(staff.get(loginId).toString());

        System.out.println("\nModify\n======");
        System.out.println("1. Name");
        System.out.println("2. Question(Forgot Password)");
        System.out.println("3. Answer");
        System.out.println("4. IC");
        System.out.println("5. Phone Number");
        System.out.println("6. Email");
        System.out.println("7. Change Password");
        System.out.println("8. Delete Account");
        System.out.println("9. Back");

        option = validation(1, 9);

        switch (option) {
            case 1: // Name
                System.out.println("Your Current Name Is: " + staff.get(loginId).getName());
                do {
                    data = modifyString("Name");
                    if (data.trim().isEmpty()) {
                        System.out.println("Name cannot be empty!");
                    }
                } while (data.trim().isEmpty());
                staff.get(loginId).setName(data);
                System.out.println("Modify Successful!! New Name: " + staff.get(loginId).getName());
                break;

            case 2: // Question
                System.out.println("Your Current Question Is: " + staff.get(loginId).getQuestion());
                data = modifyString("Question");
                staff.get(loginId).setQuestion(data);
                System.out.println("Modify Successful!! New Question: " + staff.get(loginId).getQuestion());
                break;

            case 3: // Answer
                System.out.println("Your Current Answer Is: " + staff.get(loginId).getAnswer());
                data = modifyString("Answer");
                staff.get(loginId).setAnswer(data);
                System.out.println("Modify Successful!! New Answer: " + staff.get(loginId).getAnswer());
                break;

            case 4: // IC
                System.out.println("Your Current IC Is: " + staff.get(loginId).getIc());
                do {
                    data = modifyString("IC");
                    if (!data.matches("\\d{12}")) {
                        System.out.println("Invalid IC. Must be exactly 12 digits.");
                    }
                } while (!data.matches("\\d{12}"));
                staff.get(loginId).setIc(data);
                System.out.println("Modify Successful!! New IC: " + staff.get(loginId).getIc());
                break;

            case 5: // Phone
                System.out.println("Your Current Phone Number Is: " + staff.get(loginId).getPhoneNo());
                do {
                    data = modifyString("Phone Number");
                    if (!data.matches("\\d{10,11}")) {
                        System.out.println("Invalid Phone Number. Must be 10 or 11 digits.");
                    }
                } while (!data.matches("\\d{10,11}"));
                staff.get(loginId).setPhoneNo(data);
                System.out.println("Modify Successful!! New Phone Number: " + staff.get(loginId).getPhoneNo());
                break;

            case 6: // Email
                System.out.println("Your Current Email Is: " + staff.get(loginId).getEmail());
                do {
                    data = modifyString("Email");
                    if (!(data.contains("@") && data.endsWith(".com"))) {
                        System.out.println("Invalid Email. Must contain '@' and end with '.com'.");
                    }
                } while (!(data.contains("@") && data.endsWith(".com")));
                staff.get(loginId).setEmail(data);
                System.out.println("Modify Successful!! New Email: " + staff.get(loginId).getEmail());
                break;

            case 7: // Password
                System.out.println("Your Current Password Is: " + staff.get(loginId).getPassword());
                do {
                    data = modifyString("Password");
                    if (data.length() < 6) {
                        System.out.println("Password must be at least 6 characters.");
                    }
                } while (data.length() < 6);
                staff.get(loginId).setPassword(data);
                System.out.println("Modify Successful!! New Password: " + staff.get(loginId).getPassword());
                break;

            case 8: // Delete
                loginId = deleteAccount(loginId);
                if (loginId == -1) {
                    System.out.println("Returning to main menu...");
                    return -1;
                }
                break;

            case 9:
                break;
        }
        return 0;
    }

    public String modifyString(String what) {
        String data;
        System.out.print("Enter new " + what + " :");
        data = scanner.nextLine();

        return data;
    }

    public int modifyInt(String what) {
        int data;
        System.out.print("Enter new " + what + " :");
        data = scanner.nextInt();

        return data;
    }

    //staff menu
    public void staffMenu(int loginId) {
        int option, x = 0;

        do {
            System.out.println("\nWelcome " + staff.get(loginId).getName());
            System.out.println("===========================");
            System.out.println("1. Manage Member");
            System.out.println("2. Vehicle");
            System.out.println("3. Rental Management");
            System.out.println("4. Staff Details");
            System.out.println("5. Payment Details");
            System.out.println("6. Logout");

            option = validation(1, 6);

            switch (option) {
                case 1:
                    manageMember();
                    break;

                case 2:
                    ManageVehicle ma = new ManageVehicle();
                    ma.vehicleMenu();
                    break;

                case 3:
                    ManageRental staffRental = new ManageRental();
                    staffRental.staffRentalMenu();
                    break;

                case 4:
                    int result = staffDetail(loginId);
                    if (result == -1) { // if staff have been delete
                        return; // directly back to menu
                    }
                    break;

                case 5:
                    ManagePayment.paymentMenu();
                    break;

                case 6:
                    System.out.println("Logout successful!");
                    break;
            }
        } while (option != 6);

        TextFile.writeStaff(staff);
    }

    public void back() {
        String q;
        System.out.print("Press <Enter> to back...");
        q = scanner.nextLine();
    }

    public void manageMember() {
        int option;

        do {
            System.out.println("\n======================================");
            System.out.println("\tManage Member Menu");
            System.out.println("======================================");
            System.out.println("1. All Member Details");
            System.out.println("2. Search Member");
            System.out.println("3. Modify Member Details");
            System.out.println("4. Search Member's History Of Rental");
            System.out.println("5. Delete Member");
            System.out.println("6. Filter Memebers By Register Date");
            System.out.println("7. Back");

            option = validation(1, 7);

            switch (option) {
                case 1:
                    displayAllMember();
                    break;
                case 2:
                    searchMember();
                    break;
                case 3:
                    modifyMemberDetail();
                    break;
                case 4:
                    searchMemberRentalHistory();
                    break;
                case 5:
                    deleteMemberAccount();
                    break;
                case 6:
                    filterMembersByRegistrationDate();
                    break;
                case 7:
                    System.out.println("Back");
                    break;
            }
        } while (option != 7);
    }

    public void displayAllMember() {
        int option;

        do {
            System.out.println("\n======================================");
            System.out.println("\tDisplay All Member Menu");
            System.out.println("======================================");
            System.out.println("1. Sort By Name");
            System.out.println("2. Sort By Member ID");
            System.out.println("3. All Member Details");
            System.out.println("4. Back");

            option = validation(1, 4);

            switch (option) {
                case 1: // Sort by Name
                    sortByName(member);
                    System.out.println("\n\t\t\t\tAll Members Sorted By Name");
                    printHeader();
                    for (Member m : member) {
                        printMember(m);
                    }
                    displayTotalCount(); // display total
                    System.out.print("\nPress ENTER to return to menu.....");
                    scanner.nextLine();
                    break;

                case 2: // Sort by ID
                    sortByID(member);
                    System.out.println("\n\t\t\tAll Members Sorted By Member ID");
                    printHeader();
                    for (Member m : member) {
                        printMember(m);
                    }
                    displayTotalCount(); // display total
                    System.out.print("\nPress ENTER to return to menu.....");
                    scanner.nextLine();
                    break;

                case 3: // All Member Details
                    System.out.println("\t\t\t\t\t\tAll Member Details");
                    System.out.println("===================================================================================================================");
                    System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s \n", "ID", "Name", "IC", "Phone Number", "Email");
                    System.out.println("===================================================================================================================");
                    for (Member m : member) {
                        System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s \n",
                                m.getMemberId(), m.getName(), m.getIc(), m.getPhoneNo(), m.getEmail());
                    }
                    displayTotalCount(); // display total
                    System.out.print("\nPress ENTER to return to menu.....");
                    scanner.nextLine();
                    break;

                case 4: // Back
                    break;
            }
        } while (option != 4);
    }

// display total memeber number
    private void displayTotalCount() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("Total Members: " + member.size());
        System.out.println("=".repeat(50));
    }

    // Sort by ID
    public static void sortByID(ArrayList<Member> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).getMemberId().compareToIgnoreCase(list.get(j + 1).getMemberId()) > 0) {
                    Member temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    //sort by name
    public static void sortByName(ArrayList<Member> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (list.get(j).getName().compareToIgnoreCase(list.get(j + 1).getName()) > 0) {
                    Member temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    public void filterMembersByRegistrationDate() {
        int option;
        do {
            System.out.println("\n================================================");
            System.out.println("\tFilter Members by Registration Date");
            System.out.println("================================================");
            System.out.println("1. View All Members with Registration Date");
            System.out.println("2. Filter by Specific Date");
            System.out.println("3. Filter Today's Registrations");
            System.out.println("4. Back");

            option = validation(1, 4);

            switch (option) {
                case 1:
                    displayAllMembersWithDate();
                    break;
                case 2:
                    filterBySpecificDate();
                    break;
                case 3:
                    filterTodayRegistrations();
                    break;
                case 4:
                    break;
            }
        } while (option != 4);
    }

    private void displayAllMembersWithDate() {
        System.out.println("\n\t\t All Members with Registration Date");
        printHeaderWithDate();

        for (Member m : member) {
            printMemberWithDate(m);
        }

        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    private void filterBySpecificDate() {
        System.out.print("Enter date to filter (dd/MM/yyyy): ");
        String dateStr = scanner.nextLine().trim();

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate targetDate = LocalDate.parse(dateStr, formatter);

            System.out.println("\nMembers registered on " + dateStr + ":");
            printHeaderWithDate();

            boolean found = false;
            for (Member m : member) {
                if (m.getRegistrationDateTime().toLocalDate().equals(targetDate)) {
                    printMemberWithDate(m);
                    found = true;
                }
            }

            if (!found) {
                System.out.println("No members registered on " + dateStr);
            }

        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format! Please use dd/MM/yyyy");
        }

        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    private void filterTodayRegistrations() {
        LocalDate today = LocalDate.now();

        System.out.println("\nMembers registered today:");
        printHeaderWithDate();

        boolean found = false;
        for (Member m : member) {
            if (m.getRegistrationDateTime().toLocalDate().equals(today)) {
                printMemberWithDate(m);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No members registered today");
        }

        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    private void printHeaderWithDate() {
        System.out.println("==============================================================================================================================");
        System.out.printf("%-7s | %-20s | %-14s | %-15s | %-25s | %-20s \n",
                "ID", "Name", "IC", "Phone", "Email", "Registration Date");
        System.out.println("==============================================================================================================================");
    }

    private void printMemberWithDate(Member m) {
        System.out.printf("%-7s | %-20s | %-14s | %-15s | %-25s | %-20s \n",
                m.getMemberId(),
                m.getName().length() > 20 ? m.getName().substring(0, 17) + "..." : m.getName(),
                m.getIc(),
                m.getPhoneNo(),
                m.getEmail().length() > 25 ? m.getEmail().substring(0, 22) + "..." : m.getEmail(),
                m.getFormattedRegistrationDateTime());
    }

    public void searchMember() {
        int option;
        System.out.println("\n==================================");
        System.out.println("\tSearch Member Details");
        System.out.println("==================================");
        System.out.println("1. Search Main Details");
        System.out.println("2. Search by Member ID");
        System.out.println("3. Search by Name");
        System.out.println("4. Search by IC");
        System.out.println("5. Search by Phone Number");
        System.out.println("6. Search by Email");
        System.out.println("7. Back");

        option = validation(1, 7);
        boolean found = false;
        String keyword;

        switch (option) {
            case 1:
                System.out.print("Enter Main Details (e.g. Phone Number, IC, Name...): ");
                keyword = scanner.nextLine().trim().toLowerCase();
                System.out.println("\nSearch Result: ");
                printHeader();
                for (Member m : member) {
                    if (m.getMemberId().toLowerCase().contains(keyword)
                            || m.getName().toLowerCase().contains(keyword)
                            || m.getIc().toLowerCase().contains(keyword)
                            || m.getPhoneNo().toLowerCase().contains(keyword)
                            || m.getEmail().toLowerCase().contains(keyword)) {
                        printMember(m);
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No member found with that details.");
                }
                System.out.print("Press ENTER To Back...");
                scanner.nextLine();
                break;

            case 2: //  Search by ID
                System.out.print("Enter Member ID: ");
                keyword = scanner.nextLine().trim().toLowerCase();
                System.out.println("\nSearch Result: ");
                printHeader();
                for (Member m : member) {
                    if (m.getMemberId().toLowerCase().contains(keyword)) {
                        printMember(m);
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No member found with that ID.");
                }
                System.out.print("Press ENTER To Back...");
                scanner.nextLine();
                break;

            case 3: // Search by Name
                System.out.print("Enter Name: ");
                keyword = scanner.nextLine().trim().toLowerCase();
                System.out.println("\nSearch Result: ");
                printHeader();
                for (Member m : member) {
                    if (m.getName().toLowerCase().contains(keyword)) {
                        printMember(m);
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No member found with that name.");
                }
                System.out.print("Press ENTER To Back...");
                scanner.nextLine();
                break;

            case 4: // Search by IC
                System.out.print("Enter IC: ");
                keyword = scanner.nextLine().trim().toLowerCase();
                System.out.println("\nSearch Result: ");
                printHeader();
                for (Member m : member) {
                    if (m.getIc().toLowerCase().contains(keyword)) {
                        printMember(m);
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No member found with that IC.");
                }
                System.out.print("Press ENTER To Back...");
                scanner.nextLine();
                break;

            case 5: // Search by Phone
                System.out.print("Enter Phone Number: ");
                keyword = scanner.nextLine().trim().toLowerCase();
                System.out.println("\nSearch Result: ");
                printHeader();
                for (Member m : member) {
                    if (m.getPhoneNo().toLowerCase().contains(keyword)) {
                        printMember(m);
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No member found with that phone number.");
                }
                System.out.print("Press ENTER To Back...");
                scanner.nextLine();
                break;

            case 6: // Search by Email
                System.out.print("Enter Email: ");
                keyword = scanner.nextLine().trim().toLowerCase();
                System.out.println("\nSearch Result: ");
                printHeader();
                for (Member m : member) {
                    if (m.getEmail().toLowerCase().contains(keyword)) {
                        printMember(m);
                        found = true;
                    }
                }
                if (!found) {
                    System.out.println("No member found with that email.");
                }
                System.out.print("Press ENTER To Back...");
                scanner.nextLine();
                break;

            case 7:
                System.out.println("Back Now...");
                break;
        }
    }

    public void searchMemberRentalHistory() {
        System.out.print("Enter Member ID to view rental history: ");
        String memberID = scanner.nextLine().trim();

        // Check if member exists
        Member foundMember = null;
        for (Member m : member) {
            if (m.getMemberId().equalsIgnoreCase(memberID)) {
                foundMember = m;
                break;
            }
        }

        if (foundMember == null) {
            System.out.println("Member not found!");
            System.out.print("Press ENTER to continue...");
            scanner.nextLine();
            return;
        }

        // Load rental records
        ArrayList<Rental> allRentals = TextFile.loadRentals();
        ArrayList<Rental> memberRentals = new ArrayList<>();

        // Find all rentals for this member
        for (Rental rental : allRentals) {
            if (rental.getCustomerID().equalsIgnoreCase(memberID)) {
                memberRentals.add(rental);
            }
        }

        if (memberRentals.isEmpty()) {
            System.out.println("\nNo rental history found for Member ID: " + memberID);
            System.out.print("Press ENTER to continue...");
            scanner.nextLine();
            return;
        }

        // Display member info
        System.out.println("\n" + "=".repeat(110));
        System.out.println("RENTAL HISTORY FOR: " + foundMember.getName() + " (ID: " + memberID + ")");
        System.out.println("=".repeat(110));

        // Display rental header
        System.out.printf("%-8s | %-10s | %-12s | %-12s | %-12s | %-8s | %-12s | %-10s%n",
                "RentalID", "VehicleID", "Brand", "Model", "Start Date", "Days", "Amount", "Status");
        System.out.println("-".repeat(110));

        // Calculate totals
        double totalAmount = 0;
        int totalRentals = memberRentals.size();
        int activeRentals = 0;
        int completedRentals = 0;

        // Display each rental
        for (Rental rental : memberRentals) {
            System.out.printf("%-8s | %-10s | %-12s | %-12s | %-12s | %-8d | RM%-10.2f | %-10s%n",
                    rental.getRentalID(),
                    rental.getVehicleID(),
                    rental.getVehicleBrand().length() > 12 ? rental.getVehicleBrand().substring(0, 9) + "..." : rental.getVehicleBrand(),
                    rental.getVehicleModel().length() > 12 ? rental.getVehicleModel().substring(0, 9) + "..." : rental.getVehicleModel(),
                    rental.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    rental.getDays(),
                    rental.getTotalAmount(),
                    rental.getStatus());

            totalAmount += rental.getTotalAmount();

            if (rental.getStatus().equals("ACTIVE")) {
                activeRentals++;
            } else if (rental.getStatus().equals("COMPLETED")) {
                completedRentals++;
            }
        }

        // Display summary
        System.out.println("-".repeat(90));
        System.out.println("RENTAL SUMMARY:");
        System.out.println("Total Rentals: " + totalRentals);
        System.out.println("Active Rentals: " + activeRentals);
        System.out.println("Completed Rentals: " + completedRentals);
        System.out.printf("Total Amount: RM%.2f%n", totalAmount);
        System.out.println("=".repeat(80));

        System.out.print("Press ENTER to continue...");
        scanner.nextLine();
    }

    //modify member details,information
    public void modifyMemberDetail() {
        boolean found = false;
        System.out.print("Please Enter The Member ID You Want To Modify: ");
        String keyword = scanner.nextLine().trim().toLowerCase();

        for (int i = 0; i < member.size(); i++) {
            Member m = member.get(i);
            if (m.getMemberId().toLowerCase().equals(keyword)) {
                found = true;

                System.out.println("\nSearch Result: ");
                printHeader();
                printMember(m);

                int option;
                String data;
                do {
                    System.out.println("\nModify Member (Staff Mode)\n==========================");
                    System.out.println("1. Name");
                    System.out.println("2. IC");
                    System.out.println("3. Phone Number");
                    System.out.println("4. Email");
                    System.out.println("5. Back");
                    option = validation(1, 5);

                    switch (option) {
                        case 1: // Name
                            do {
                                data = modifyString("Name");
                                if (data.trim().isEmpty()) {
                                    System.out.println("Name cannot be empty!");
                                }
                            } while (data.trim().isEmpty());
                            m.setName(data);
                            System.out.println("Modify Successful!! \n New Name: " + m.getName());
                            break;

                        case 2: // IC
                            do {
                                data = modifyString("IC");
                                if (!data.matches("\\d{12}")) {
                                    System.out.println("Invalid IC. Must be exactly 12 digits.");
                                }
                            } while (!data.matches("\\d{12}"));
                            m.setIc(data);
                            System.out.println("Modify Successful!! \nNew IC: " + m.getIc());
                            break;

                        case 3: // Phone
                            do {
                                data = modifyString("Phone Number");
                                if (!data.matches("\\d{10,11}")) {
                                    System.out.println("Invalid Phone Number. Must be 10 or 11 digits.");
                                }
                            } while (!data.matches("\\d{10,11}"));
                            m.setPhoneNo(data);
                            System.out.println("Modify Successful!! \nNew Phone Number: " + m.getPhoneNo());
                            break;

                        case 4: // Email
                            do {
                                data = modifyString("Email");
                                if (!(data.contains("@") && data.endsWith(".com"))) {
                                    System.out.println("Invalid Email. Must contain '@' and end with '.com'.");
                                }
                            } while (!(data.contains("@") && data.endsWith(".com")));
                            m.setEmail(data);
                            System.out.println("Modify Successful!! \nNew Email: " + m.getEmail());
                            break;

                        case 5:
                            System.out.println("Returning to staff menu...");
                            break;
                    }
                    TextFile.writeMember(member);
                } while (option != 5);

                break;
            }
        }

        if (!found) {
            System.out.println("No member found with that ID.");
        }
    }

    //staff delete member account
    public void deleteMemberAccount() {
        System.out.print("Please Enter The Member ID You Want To Delete: ");
        String memberId = scanner.nextLine().trim().toLowerCase();

        Member target = null;
        int index = -1;

        // find member
        for (int i = 0; i < member.size(); i++) {
            if (member.get(i).getMemberId().toLowerCase().equals(memberId)) {
                target = member.get(i);
                index = i;
                break;
            }
        }

        if (target == null) {
            System.out.println("\nNo member found with that ID.");
            return;
        }

        System.out.println("\nMember Found:");
        printHeader();
        printMember(target);

        // confirm delete
        System.out.print("\nAre you sure you want to delete this member? (1 = Yes, 0 = No): ");
        int option = validation(0, 1);

        if (option == 1) {
            member.remove(index);
            System.out.println("Member deleted successfully.");
            TextFile.writeMember(member);
        } else {
            System.out.println("Deletion cancelled.");
        }

    }

    public void printHeader() {
        System.out.println("===================================================================================================================");
        System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s \n", "ID", "Name", "IC", "Phone Number", "Email");
        System.out.println("===================================================================================================================");
    }

    //print member details
    public void printMember(Member m) {
        System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s \n",
                m.getMemberId(), m.getName(), m.getIc(), m.getPhoneNo(), m.getEmail());
    }

    public int validation(int min, int max) {
        int option = -1;
        while (true) {
            try {
                System.out.print("\nEnter option (" + min + "-" + max + ") > ");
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
}
