package vehiclerentalservice;

public class Member extends Person {

    public Member(String memberId, String name, String ic, String phoneNo, String email, 
                  String question, String answer, String password) {
        super(memberId, name, ic, phoneNo, email, question, answer, password);
    }

    @Override
    public String getUserType() {
        return "Member";
    }

    public String getMemberId() {
        return super.getId();
    }

    public void setMemberId(String memberId) {
        super.setId(memberId);
    }

    @Override
    public String toString() {
        return "Member ID = " + getId()
                + "\nName = " + getName()
                + "\nIC = " + getIc()
                + "\nPhone Number = " + getPhoneNo()
                + "\nEmail = " + getEmail()
                + "\nQuestion = " + getQuestion()
                + "\nAnswer = " + getAnswer()
                + "\nPassword = " + getPassword();
    }
}