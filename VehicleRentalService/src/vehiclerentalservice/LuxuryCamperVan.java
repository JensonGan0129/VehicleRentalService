package vehiclerentalservice;

public class LuxuryCamperVan extends Vehicle {
    private boolean hasLuxuryBed;

public LuxuryCamperVan(String id, String brand, String model, double price, boolean hasLuxuryBed, boolean available) {
    super(id, brand, model, price, available);
    this.hasLuxuryBed = hasLuxuryBed;
}
    public boolean isHasLuxuryBed() {
        return hasLuxuryBed;
    }

    public void setHasLuxuryBed(int bedInt) {
        this.hasLuxuryBed = (bedInt == 1);
    }

}
