/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vehiclerentalservice;

import java.util.ArrayList;
import java.util.Scanner;

public class ManageMember {

    private ArrayList<Member> member = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);

    public ManageMember() {
        member = TextFile.loadMember();
    }

    public int memberLogin() {
        String id, pass;

        System.out.println("\nLogin");
        System.out.println("=====");
        System.out.print("Enter your id : ");
        id = scanner.nextLine();
        System.out.print("Enter your password : ");
        pass = scanner.nextLine();

        for (int i = 0; i < member.size(); i++) {
            if (id.equals(member.get(i).getMemberId()) && pass.equals(member.get(i).getPassword())) {
                System.out.println("Login Successful!!");

                return i;
            }
        }

        return -1;
    }

    public int memberReg() {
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
            for (Member m : member) {
                if (m.getMemberId().equals(id)) {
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

        Member temp = new Member(id, name, ic, phoneNo, email, ques, answer, pass);
        member.add(temp);
        
        TextFile.writeMember(member);

        System.out.println("Register Successful, Login Now!\n");
        return member.size() - 1;
    }

    public int memberForgotPassword() {
        String temp, answer;
        System.out.println("\nForgot Password\n===============");
        System.out.print("Enter your ID : ");
        temp = scanner.nextLine();

        for (int i = 0; i < member.size(); i++) {
            if (member.get(i).getMemberId().equals(temp)) {
                System.out.println(member.get(i).getQuestion());
                System.out.print("Answer : ");
                answer = scanner.nextLine();

                if (member.get(i).getAnswer().equals(answer)) {
                    System.out.print("Enter new password : ");
                    temp = scanner.nextLine();
                    member.get(i).setPassword(temp);
                    
                    TextFile.writeMember(member);
                    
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
            if (loginId >= 0 && loginId < member.size()) {
                member.remove(loginId);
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

    public void printHeader() {
        System.out.println("=================================================================================================================================");
        System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s | %-12s \n", 
                          "ID", "Name", "IC", "Phone Number", "Email", "Balance");
        System.out.println("=================================================================================================================================");
    }

    public int memberDetail(int loginId, Member m) {
        int option, x;
        String data;
        System.out.println("\n\t\t\t\t\t\tMember Detail");

        // Updated header to include balance
        System.out.println("=================================================================================================================================");
        System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s | %-12s \n", 
                          "ID", "Name", "IC", "Phone Number", "Email", "Balance");
        System.out.println("=================================================================================================================================");

        // Get member balance and display it
        double balance = Report.getMemberBalance(m.getMemberId());
        System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s | RM%-10.2f \n",
                m.getMemberId(), m.getName(), m.getIc(), m.getPhoneNo(), m.getEmail(), balance);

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
                System.out.println("Your Current Name Is: " + member.get(loginId).getName());
                do {
                    data = modifyString("Name");
                    if (data.trim().isEmpty()) {
                        System.out.println("Name cannot be empty!");
                    }
                } while (data.trim().isEmpty());
                member.get(loginId).setName(data);
                System.out.println("Modify Successful!! New Name: " + member.get(loginId).getName());
                break;

            case 2: // Question
                System.out.println("Your Current Question Is: " + member.get(loginId).getQuestion());
                data = modifyString("Question");
                member.get(loginId).setQuestion(data);
                System.out.println("Modify Successful!! New Question: " + member.get(loginId).getQuestion());
                break;

            case 3: // Answer
                System.out.println("Your Current Answer Is: " + member.get(loginId).getAnswer());
                data = modifyString("Answer");
                member.get(loginId).setAnswer(data);
                System.out.println("Modify Successful!! New Answer: " + member.get(loginId).getAnswer());
                break;

            case 4: // IC
                System.out.println("Your Current IC Is: " + member.get(loginId).getIc());
                do {
                    data = modifyString("IC");
                    if (!data.matches("\\d{12}")) {
                        System.out.println("Invalid IC. Must be exactly 12 digits.");
                    }
                } while (!data.matches("\\d{12}"));
                member.get(loginId).setIc(data);
                System.out.println("Modify Successful!! New IC: " + member.get(loginId).getIc());
                break;

            case 5: // Phone
                System.out.println("Your Current Phone Number Is: " + member.get(loginId).getPhoneNo());
                do {
                    data = modifyString("Phone Number");
                    if (!data.matches("\\d{10,11}")) {
                        System.out.println("Invalid Phone Number. Must be 10 or 11 digits.");
                    }
                } while (!data.matches("\\d{10,11}"));
                member.get(loginId).setPhoneNo(data);
                System.out.println("Modify Successful!! New Phone Number: " + member.get(loginId).getPhoneNo());
                break;

            case 6: // Email
                System.out.println("Your Current Email Is: " + member.get(loginId).getEmail());
                do {
                    data = modifyString("Email");
                    if (!(data.contains("@") && data.endsWith(".com"))) {
                        System.out.println("Invalid Email. Must contain '@' and end with '.com'.");
                    }
                } while (!(data.contains("@") && data.endsWith(".com")));
                member.get(loginId).setEmail(data);
                System.out.println("Modify Successful!! New Email: " + member.get(loginId).getEmail());
                break;

            case 7: // Password
                System.out.println("Your Current Password Is: " + member.get(loginId).getPassword());
                do {
                    data = modifyString("Password");
                    if (data.length() < 6) {
                        System.out.println("Password must be at least 6 characters.");
                    }
                } while (data.length() < 6);
                member.get(loginId).setPassword(data);
                System.out.println("Modify Successful!! New Password: " + member.get(loginId).getPassword());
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
    

    public void memberMenu(int loginId) {
        int option, x = 0;

        do {
            System.out.println("\nWelcome " + member.get(loginId).getName());
            System.out.println("===========================");
            System.out.println("1. Rent RV & Return RV Now");
            System.out.println("2. Rental History");
            System.out.println("3. Top Up");
            System.out.println("4. Member Details");
            System.out.println("5. Logout");

            option = validation(1, 5);

            switch (option) {
                case 1:
                    ManageRental manageRental = new ManageRental();
                    manageRental.rentalMenu(member.get(loginId).getMemberId());
                    break;

                case 2:
                    ManageRental manageRental2 = new ManageRental();
                    manageRental2.displayRentalHistory(member.get(loginId).getMemberId());
                    break;

                case 3:
                    TopUp.startTopUp(member.get(loginId).getMemberId()); 
                    break;

                case 4:
                    int result = memberDetail(loginId, member.get(loginId));
                    if (result == -1) { // delete successful
                        option = 5; // back to menu
                    }
                    break;
                case 5:
                    System.out.println("Logout successful!");

            }
        } while (option != 5);

        TextFile.writeMember(member);
    }

    public void back() {
        String q;
        System.out.print("Press <Enter> to back...");
        q = scanner.nextLine();
    }

    public void printMember(Member m) {
        double balance = Report.getMemberBalance(m.getMemberId());
        System.out.printf("%-7s | %-30s | %-14s | %-15s | %-35s | RM%-10.2f \n",
                m.getMemberId(), m.getName(), m.getIc(), m.getPhoneNo(), m.getEmail(), balance);
    }
}
