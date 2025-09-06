package vehiclerentalservice;

import java.util.ArrayList;
import java.util.Scanner;

public class ManageStaff {

    private ArrayList<Staff> staff = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);

    public ManageStaff() {
        staff = TextFile.loadStaff();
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
            System.out.println("3. ");
            System.out.println("4. Staff Details");
            System.out.println("5. Logout");

            option = validation(1, 5);

            switch (option) {
                case 1:
                    manageMember();
                    break;

                case 2:
                    ManageVehicle ma = new ManageVehicle();
                    ma.vehicleMenu();
                    break;

                case 3:

                    break;

                case 4:
                    int result = staffDetail(loginId);
                    if (result == -1) { // if staff have been delete
                        return; // directly back to menu
                    }
                    break;
                case 5:
                    System.out.println("Logout successful!");

            }
        } while (option != 5);

        TextFile.writeStaff(staff);
    }

    public void back() {
        String q;
        System.out.print("Press <Enter> to back...");
        q = scanner.nextLine();
    }

    public void manageMember() {
        int option;

        System.out.println("\nManage Menu");
        System.out.println("1. All Member Details");
        System.out.println("2. Search Member");
        System.out.println("3. Modify Member Details");
        System.out.println("4. History Of Rentr");
        System.out.println("5. Delete Member");
        System.out.println("6. Back");

        option = validation(1, 5);

        switch (option) {
            case 1:
                //all member details
                break;
            case 2:
                //search member
                break;
            case 3:
                //modify member details
                break;
            case 4:
                // diaplay history of rent
                break;
            case 5:
                //delete member
                break;
            case 6:
                System.out.println("Back");
                break;
        }

    }

    public int validation(int min, int max) {
        int option;

        while (true) {
            System.out.print("Enter option (" + min + "-" + max + ") > ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid Enter !");
                scanner.next();
            } else {
                option = scanner.nextInt();
                scanner.nextLine();

                if (option < min || option > max) {
                    System.out.println("Invalid Enter !");
                } else {
                    break;
                }
            }
        }

        return option;
    }

}
