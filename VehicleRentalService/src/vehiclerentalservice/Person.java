 package vehiclerentalservice;

public abstract class Person {
    
    protected String id;
    protected String name;
    protected String ic;
    protected String phoneNo;
    protected String email;
    protected String question;
    protected String answer;
    protected String password;
    
    public Person(String id, String name, String ic, String phoneNo, String email, 
                  String question, String answer, String password) {
        this.id = id;
        this.name = name;
        this.ic = ic;
        this.phoneNo = phoneNo;
        this.email = email;
        this.question = question;
        this.answer = answer;
        this.password = password;
    }


    public abstract String getUserType();

 
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIc() {
        return ic;
    }

    public void setIc(String ic) {
        this.ic = ic;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "ID = " + id
                + "\nName = " + name
                + "\nIC = " + ic
                + "\nPhone Number = " + phoneNo
                + "\nEmail = " + email
                + "\nQuestion = " + question
                + "\nAnswer = " + answer
                + "\nPassword = " + password
                + "\nUser Type = " + getUserType();
    }
}