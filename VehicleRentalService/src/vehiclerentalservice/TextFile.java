package vehiclerentalservice;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

class TextFile {

    //read member
    public static ArrayList<Member> loadMember() {
        ArrayList<Member> member = new ArrayList<>();
        try {
            File prod = new File("member.txt");
            Scanner reader = new Scanner(prod);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] data = line.split("\\|");

                if (data.length >= 8) {
                    String id = data[0];
                    String name = data[1];
                    String ic = data[2];
                    String phoneNo = data[3];
                    String email = data[4];
                    String question = data[5];
                    String answer = data[6];
                    String pass = data[7];

                    Member memberTemp = new Member(id, name, ic, phoneNo, email, question, answer, pass);
                    member.add(memberTemp);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
        return member;
    }

    //read staff
    public static ArrayList<Staff> loadStaff() {
        ArrayList<Staff> staff = new ArrayList<>();
        try {
            File prod = new File("staff.txt");
            Scanner reader = new Scanner(prod);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] data = line.split("\\|");

                 if (data.length >= 8) {
                    String id = data[0];
                    String name = data[1];
                    String ic = data[2];
                    String phoneNo = data[3];
                    String email = data[4];
                    String question = data[5];
                    String answer = data[6];
                    String pass = data[7];

                    Staff staffTemp = new Staff(id, name, ic, phoneNo, email, question, answer, pass);
                    staff.add(staffTemp);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
        return staff;
    }

    //write member inside text file
    public static void writeMember(ArrayList<Member> member) {
        try {
            FileWriter myWriter = new FileWriter("member.txt");

            for (int i = 0; i < member.size(); i++) {
                myWriter.write(
                        member.get(i).getMemberId() + "|"
                        + member.get(i).getName() + "|"
                        + member.get(i).getIc() + "|"
                        + member.get(i).getPhoneNo() + "|"
                        + member.get(i).getEmail() + "|"
                        + member.get(i).getQuestion() + "|"
                        + member.get(i).getAnswer() + "|"
                        + member.get(i).getPassword() + "|\n"
                );
            }

            myWriter.close();
        } catch (IOException e) {
            System.out.println("Problem write file.");
            e.printStackTrace();
        }
    }

    //write staff inside text file
    public static void writeStaff(ArrayList<Staff> staff) {
        try {
            FileWriter myWriter = new FileWriter("staff.txt");

            for (int i = 0; i < staff.size(); i++) {
                myWriter.write(staff.get(i).getStaffId() + "|" + staff.get(i).getPassword() + "|" + staff.get(i).getName() + "|"
                        + staff.get(i).getQuestion() + "|" + staff.get(i).getAnswer() + "|\n");
            }

            myWriter.close();
        } catch (IOException e) {
            System.out.println("Problem write file.");
            e.printStackTrace();
        }
    }
}
