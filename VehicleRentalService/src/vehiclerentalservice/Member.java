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
                + "\nQuestion = " + question
                + "\nAnswer = " + answer
                + "\nPassword = " + password;
    }
}