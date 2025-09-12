package vehiclerentalservice;

public class StandardCamperVan extends Vehicle {

    private boolean hasKitchen;


    public StandardCamperVan(String id, String brand, String model, double price, boolean hasKitchen, boolean available, String description) {
        super(id, brand, model, price, available, description); 
        this.hasKitchen = hasKitchen;
    }

    public boolean isHasKitchen() {
        return hasKitchen;
    }

    public void setHasKitchen(int kitchenInt) {
        this.hasKitchen = (kitchenInt == 1);
    }

}
