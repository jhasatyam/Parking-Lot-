package commands;

import models.Vehicle;
import services.ParkingLotManager;
import services.VehicleFactory;

/**
 * Legacy UnparkVehicleCommand - kept for backward compatibility
 * New code should use the modern ModernCommandService
 */
public class UnparkVehicleCommand implements Command {
    public void execute(String[] args) {
        ParkingLotManager parkingLotManager = ParkingLotManager.getInstance();
        Vehicle vehicle = VehicleFactory.getVehicle("TRUCK", "TRUCK_1234");
        parkingLotManager.printTicketInfo(vehicle.getId());
        parkingLotManager.unParkVehicle(vehicle.getId());
    }
}