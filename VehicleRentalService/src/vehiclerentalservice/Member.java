package vehiclerentalservice;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Member extends Person {

    private LocalDateTime registrationDateTime;

    public Member(String memberId, String name, String ic, String phoneNo, String email,
            String question, String answer, String password) {
        super(memberId, name, ic, phoneNo, email, question, answer, password);
        this.registrationDateTime = LocalDateTime.now(); // 添加这一行
    }

    public Member(String memberId, String name, String ic, String phoneNo, String email,
            String question, String answer, String password, LocalDateTime registrationDateTime) {
        super(memberId, name, ic, phoneNo, email, question, answer, password);
        this.registrationDateTime = registrationDateTime;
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
                + "\nRegistration Date = " + getFormattedRegistrationDateTime() // 添加这一行
                + "\nQuestion = " + question
                + "\nAnswer = " + answer
                + "\nPassword = " + password;
    }
}
