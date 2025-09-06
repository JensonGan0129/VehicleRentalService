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
        return super.getId();
    }

    public void setStaffId(String staffId) {
        super.setId(staffId);
    }

    @Override
    public String toString() {
        return "Staff ID = " + getId()
                + "\nName = " + getName()
                + "\nIC = " + getIc()
                + "\nPhone Number = " + getPhoneNo()
                + "\nEmail = " + getEmail()
                + "\nQuestion = " + getQuestion()
                + "\nAnswer = " + getAnswer()
                + "\nPassword = " + getPassword();
    }
}