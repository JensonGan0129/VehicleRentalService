package vehiclerentalservice;

public class Staff extends Person {
    
    public Staff(String staffId, String name, String ic, String phoneNo, String email, 
                 String question, String answer, String password) {
        super(staffId, name, ic, phoneNo, email, question, answer, password);
    }
    
    @Override
    public String getUserType() {
        return "Staff";
    }
    
    public String getStaffId() {
        return id;
    }
    
    public void setStaffId(String staffId) {
        this.id = staffId; 
    }
    
    @Override
    public String toString() {
        return "Staff ID = " + id        
                + "\nName = " + name
                + "\nIC = " + ic
                + "\nPhone Number = " + phoneNo
                + "\nEmail = " + email
                + "\nQuestion = " + question
                + "\nAnswer = " + answer
                + "\nPassword = " + password;
    }
}