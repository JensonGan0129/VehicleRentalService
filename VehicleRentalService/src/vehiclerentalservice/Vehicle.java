package vehiclerentalservice;

public abstract class Vehicle {

    private String vehicleID;
    private String brand;
    private String model;
    private double pricePerDay;
    private boolean available;
    private String description;

    public Vehicle(String vehicleID, String brand, String model, double price, String description) {
        this(vehicleID, brand, model, price, true, description);
    }

    public Vehicle(String vehicleID, String brand, String model, double price) {
        this(vehicleID, brand, model, price, true, "");
    }

    public Vehicle(String vehicleID, String brand, String model, double price, boolean available, String description) {
        this.vehicleID = vehicleID;
        this.brand = brand;
        this.model = model;
        this.pricePerDay = price;
        this.available = available;
        this.description = description;
    }

    // --- Getter / Setter ---
    public String getVehicleID() {
        return vehicleID;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setVehicleID(String vehicleID) {
        this.vehicleID = vehicleID;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setPricePerDay(double pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public void setAvailable(int availableInt) {
        this.available = (availableInt == 1);
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    private String formatString(String str, int maxLength) {
        if (str.length() > maxLength) {
            return str.substring(0, maxLength - 3) + "...";
        }
        return str;
    }

    // displayInfo()
    public void displayInfo() {
        String type;
        String feature;

        if (this instanceof StandardCamperVan) {
            type = "Standard";
            feature = ((StandardCamperVan) this).isHasKitchen() ? "Kitchen: Yes" : "Kitchen: No";
        } else if (this instanceof LuxuryCamperVan) {
            type = "Luxury";
            feature = ((LuxuryCamperVan) this).isHasLuxuryBed() ? "Bed: Yes" : "Bed: No";
        } else {
            type = "Unknown";
            feature = "-";
        }

        System.out.printf("%-6s | %-10s | %-12s | RM%-9.2f | %-8s | %-12s | %-10s | %s\n",
                getVehicleID(),
                formatString(getBrand(), 10),
                formatString(getModel(), 12),
                getPricePerDay(),
                type, feature,
                (isAvailable() ? "Available" : "Not Avail"), (description == null || description.isEmpty() ? "-" : description));
    }

}
