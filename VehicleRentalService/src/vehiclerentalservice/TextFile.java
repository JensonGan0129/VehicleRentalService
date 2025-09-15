package vehiclerentalservice;

import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

class TextFile {

    //read member
    public static ArrayList<Member> loadMember() {
        ArrayList<Member> member = new ArrayList<>();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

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

                    LocalDateTime registrationDateTime;
                    if (data.length >= 9 && !data[8].isEmpty()) {
                        registrationDateTime = LocalDateTime.parse(data[8], dateTimeFormatter);
                    } else {
                        registrationDateTime = LocalDateTime.now();
                    }

                    // 添加 balance 读取
                    double balance = 0.0;
                    if (data.length >= 10 && !data[9].isEmpty()) {
                        try {
                            balance = Double.parseDouble(data[9]);
                        } catch (NumberFormatException e) {
                            balance = 0.0;
                        }
                    }

                    // 使用新的构造器
                    Member memberTemp = new Member(id, name, ic, phoneNo, email, question, answer, pass, registrationDateTime, balance);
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
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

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
                        + member.get(i).getPassword() + "|"
                        + member.get(i).getRegistrationDateTime().format(dateTimeFormatter) + "|"
                        + member.get(i).getBalance() + "\n" // 添加 balance 字段
                );
            }

            myWriter.close();
        } catch (IOException e) {
            System.out.println("Problem write file.");
            e.printStackTrace();
        }
    }

    public static ArrayList<Payment> loadPayment() {
        ArrayList<Payment> payments = new ArrayList<>();
        try {
            File prod = new File("payment.txt");
            Scanner reader = new Scanner(prod);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] data = line.split("\\|");

                if (data.length >= 6) {
                    String paymentId = data[0];
                    String memberId = data[1];
                    String type = data[2];
                    double amount = Double.parseDouble(data[3]);
                    String method = data[4];
                    String datetime = data[5];

                    Payment paymentTemp = new Payment(paymentId, memberId, type, amount, method, datetime);
                    payments.add(paymentTemp);
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred while loading payments.");
            e.printStackTrace();
        }
        return payments;
    }

    public static void writePayment(ArrayList<Payment> payments) {
        try {
            FileWriter myWriter = new FileWriter("payment.txt");
            for (Payment p : payments) {
                myWriter.write(
                        p.getPaymentId() + "|"
                        + p.getMemberId() + "|"
                        + p.getType() + "|"
                        + p.getAmount() + "|"
                        + p.getMethod() + "|"
                        + p.getDateTime() + "\n"
                );
            }
            myWriter.close();
        } catch (IOException e) {
            System.out.println("Problem writing payment file.");
            e.printStackTrace();
        }
    }

    public static void appendPayment(Payment payment) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("payment.txt", true))) {
            writer.write(payment.toString());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error appending payment.");
            e.printStackTrace();
        }
    }

    //write staff inside text file
    public static void writeStaff(ArrayList<Staff> staff) {
        try {
            FileWriter myWriter = new FileWriter("staff.txt");

            for (int i = 0; i < staff.size(); i++) {
                myWriter.write(
                        staff.get(i).getStaffId() + "|"
                        + staff.get(i).getName() + "|"
                        + staff.get(i).getIc() + "|"
                        + staff.get(i).getPhoneNo() + "|"
                        + staff.get(i).getEmail() + "|"
                        + staff.get(i).getQuestion() + "|"
                        + staff.get(i).getAnswer() + "|"
                        + staff.get(i).getPassword() + "|\n"
                );
            }

            myWriter.close();
        } catch (IOException e) {
            System.out.println("Problem write file.");
            e.printStackTrace();
        }
    }

    // read vehicles.txt
    public static ArrayList<Vehicle> loadVehicles() {
        ArrayList<Vehicle> vehicles = new ArrayList<>();
        try {
            File file = new File("vehicles.txt");
            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                String[] data = line.split("\\|");
                if (data.length >= 8) {
                    String id = data[0];
                    String brand = data[1];
                    String model = data[2];
                    double price = Double.parseDouble(data[3]);
                    String type = data[4];
                    boolean feature = Boolean.parseBoolean(data[5]);
                    boolean available = Boolean.parseBoolean(data[6]);
                    String description = data[7];

                    if (type.equalsIgnoreCase("Standard")) {
                        vehicles.add(new StandardCamperVan(id, brand, model, price, feature, available, description));
                    } else if (type.equalsIgnoreCase("Luxury")) {
                        vehicles.add(new LuxuryCamperVan(id, brand, model, price, feature, available, description));
                    }
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("vehicles.txt not found, starting with empty list.");
        }
        return vehicles;
    }

    public static void writeVehicles(ArrayList<Vehicle> vehicles) {
        try {
            FileWriter writer = new FileWriter("vehicles.txt");
            for (Vehicle v : vehicles) {
                if (v instanceof StandardCamperVan) {
                    StandardCamperVan sc = (StandardCamperVan) v;
                    writer.write(sc.getVehicleID() + "|" + sc.getBrand() + "|" + sc.getModel() + "|"
                            + sc.getPricePerDay() + "|Standard|" + sc.isHasKitchen() + "|" + sc.isAvailable() + "|" + sc.getDescription() + "\n");
                } else if (v instanceof LuxuryCamperVan) {
                    LuxuryCamperVan lc = (LuxuryCamperVan) v;
                    writer.write(lc.getVehicleID() + "|" + lc.getBrand() + "|" + lc.getModel() + "|"
                            + lc.getPricePerDay() + "|Luxury|" + lc.isHasLuxuryBed() + "|" + lc.isAvailable() + "|" + lc.getDescription() + "\n");
                }
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("Error writing to vehicles.txt");
            e.printStackTrace();
        }
    }

    public static void writeRentals(ArrayList<Rental> rentals) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("rentals.txt"))) {
            for (Rental rental : rentals) {
                writer.println(rental.toFileString());
            }
            System.out.println("Rentals saved successfully.");
        } catch (SecurityException e) {
            System.err.println("Permission denied: Cannot write to rentals.txt");
            System.err.println("Please check file permissions.");
        } catch (IOException e) {
            System.err.println("File I/O Error: " + e.getMessage());
            System.err.println("Failed to save rental data. Please try again.");
        } catch (Exception e) {
            System.err.println("Unexpected error while saving rentals: " + e.getMessage());
        }
    }

    public static ArrayList<Rental> loadRentals() {
        ArrayList<Rental> rentals = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (BufferedReader reader = new BufferedReader(new FileReader("rentals.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 13) {
                    try {
                        String rentalID = data[0];
                        String customerID = data[1];
                        String customerName = data[2];
                        String vehicleID = data[3];
                        String vehicleBrand = data[4];
                        String vehicleModel = data[5];
                        LocalDate startDate = LocalDate.parse(data[6], formatter);
                        LocalDate endDate = LocalDate.parse(data[7], formatter);
                        int days = Integer.parseInt(data[8]);
                        double dailyRate = Double.parseDouble(data[9]);
                        double totalAmount = Double.parseDouble(data[10]);
                        String status = data[11];
                        LocalDate actualReturnDate = null;
                        if (!data[12].equals("null")) {
                            actualReturnDate = LocalDate.parse(data[12], formatter);
                        }

                        Rental rental = new Rental(
                                rentalID, customerID, customerName, vehicleID,
                                vehicleBrand, vehicleModel, startDate, endDate,
                                days, dailyRate, totalAmount, status, actualReturnDate
                        );
                        rentals.add(rental);

                    } catch (Exception e) {
                        // 如果某一行数据坏掉，就跳过
                        // System.out.println("Error parsing rental data: " + e.getMessage());
                    }
                }
            }
            // System.out.println("Rentals loaded successfully. Total: " + rentals.size());
        } catch (FileNotFoundException e) {
            // 不显示任何东西，直接返回空的 rentals 列表
        } catch (IOException e) {
            // System.out.println("Error loading rentals: " + e.getMessage());
        }

        return rentals;
    }
}
