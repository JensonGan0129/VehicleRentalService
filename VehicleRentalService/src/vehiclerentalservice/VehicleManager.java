package vehiclerentalservice;

import java.util.ArrayList;

public class VehicleManager {
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    // 添加新车辆
    public void addVehicle(Vehicle v) {
        vehicles.add(v);
        System.out.println("Vehicle added: " + v.getBrand() + " " + v.getModel());
    }

    // 显示可租车辆
    public void displayAvailableVehicles() {
        System.out.println("\n--- Available Vehicles ---");
        for (Vehicle v : vehicles) {
            if (v.isAvailable()) {
                v.displayInfo(); // 多态调用
            }
        }
    }

    // 根据 ID 查找车辆
    public Vehicle findVehicleByID(String vehicleID) {
        for (Vehicle v : vehicles) {
            if (v.getVehicleID().equalsIgnoreCase(vehicleID)) {
                return v;
            }
        }
        return null;
    }
}