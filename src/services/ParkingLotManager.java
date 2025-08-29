package services;

import models.ParkingLot;
import models.ParkingSlot;
import models.Vehicle;

/**
 * Legacy ParkingLotManager - kept for backward compatibility
 * New code should use the modern ParkingService from core.services package
 */
public class ParkingLotManager {
    private static ParkingLotManager parkingLotInstance;
    private static ParkingLot parkingLot;

    private ParkingLotManager() {
    }

    public static ParkingLotManager getInstance() {
        if (parkingLotInstance == null) {
            parkingLotInstance = new ParkingLotManager();
        }
        return parkingLotInstance;
    }

    public void addParkingLot(String id) {
        parkingLot = new ParkingLot(id);
    }

    public void addParkingFloor(String floor_id) {
        parkingLot.addParkingFloor(floor_id);
    }

    public void addParkingSlot(String floor_id, ParkingSlot parkingSlot) {
        parkingLot.addParkingSlot(floor_id, parkingSlot);
    }

    public void parkVehicle(Vehicle vehicle) {
        parkingLot.parkVehicle(vehicle);
    }

    public void unParkVehicle(String vehicleId) {
        parkingLot.unParkVehicle(vehicleId);
    }

    public void printTicketInfo(String vehicleId) {
        // This method is deprecated - use modern ParkingService instead
        System.out.println("This method is deprecated. Use modern ParkingService for ticket information.");
    }
}
