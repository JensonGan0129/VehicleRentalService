
package vehiclerentalservice;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Member extends Person {

    private LocalDateTime registrationDateTime;
    private double balance = 0.0; // 添加 balance 字段

    public Member(String memberId, String name, String ic, String phoneNo, String email,
            String question, String answer, String password) {
        super(memberId, name, ic, phoneNo, email, question, answer, password);
        this.registrationDateTime = LocalDateTime.now(); 
        this.balance = 0.0;
    }

    public Member(String memberId, String name, String ic, String phoneNo, String email,
            String question, String answer, String password, LocalDateTime registrationDateTime) {
        super(memberId, name, ic, phoneNo, email, question, answer, password);
        this.registrationDateTime = registrationDateTime;
        this.balance = 0.0;
    }

    // 添加带 balance 参数的构造器
    public Member(String memberId, String name, String ic, String phoneNo, String email,
            String question, String answer, String password, LocalDateTime registrationDateTime, double balance) {
        super(memberId, name, ic, phoneNo, email, question, answer, password);
        this.registrationDateTime = registrationDateTime;
        this.balance = balance;
    }

    public LocalDateTime getRegistrationDateTime() {
        return registrationDateTime;
    }

    public String getFormattedRegistrationDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return registrationDateTime.format(formatter);
    }

    public String getRegistrationDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return registrationDateTime.format(formatter);
    }

    // 添加 balance 的 getter 和 setter
    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String getUserType() {
        return "Member";
    }

    public String getMemberId() {
        return id;
    }

    public void setMemberId(String memberId) {
        this.id = memberId;
    }

    @Override
    public String toString() {
        return "Member ID = " + id
                + "\nName = " + name
                + "\nIC = " + ic
                + "\nPhone Number = " + phoneNo
                + "\nEmail = " + email
                + "\nBalance = RM" + String.format("%.2f", balance)  // 添加 balance 显示
                + "\nRegistration Date = " + getFormattedRegistrationDateTime() 
                + "\nQuestion = " + question
                + "\nAnswer = " + answer
                + "\nPassword = " + password;
    }
}