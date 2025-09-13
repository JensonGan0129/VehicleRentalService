package vehiclerentalservice;

public class Payment {
    private String paymentId;
    private String memberId;
    private String type;    
    private double amount;
    private String method;
    private String dateTime;

    public Payment(String paymentId, String memberId, String type, double amount, String method, String dateTime) {
        this.paymentId = paymentId;
        this.memberId = memberId;
        this.type = type;
        this.amount = amount;
        this.method = method;
        this.dateTime = dateTime;
    }

    public String getPaymentId() { return paymentId; }
    public String getMemberId() { return memberId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getDateTime() { return dateTime; }

    @Override
    public String toString() {
        return paymentId + "|" + memberId + "|" + type + "|" + amount + "|" + method + "|" + dateTime;
    }
}
