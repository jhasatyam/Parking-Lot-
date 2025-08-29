package commands;

import models.Vehicle;
import services.ParkingLotManager;
import services.VehicleFactory;

public class ParkVehicleCommand implements Command {
    public void execute(String[] args) {

        ParkingLotManager parkingLotManager = ParkingLotManager.getInstance();
        Vehicle vehicle = VehicleFactory.getVehicle("TRUCK", "TRUCK_1234");
        parkingLotManager.parkVehicle(vehicle);
        vehicle = VehicleFactory.getVehicle("TRUCK", "TRUCK_1234567");
        parkingLotManager.parkVehicle(vehicle);

    }
}
