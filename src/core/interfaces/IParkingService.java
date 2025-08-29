package core.interfaces;

import models.ParkingLot;
import models.ParkingSlot;
import models.Vehicle;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Service interface for parking operations
 * Follows Service Layer Pattern for business logic abstraction
 */
public interface IParkingService {
    
    /**
     * Create a new parking lot
     * @param id Parking lot ID
     * @param floors Number of floors
     * @param slotsPerFloor Number of slots per floor
     * @return Created parking lot
     */
    CompletableFuture<ParkingLot> createParkingLot(String id, int floors, int slotsPerFloor);
    
    /**
     * Park a vehicle
     * @param vehicle The vehicle to park
     * @return Parking slot where vehicle is parked
     */
    CompletableFuture<ParkingSlot> parkVehicle(Vehicle vehicle);
    
    /**
     * Unpark a vehicle
     * @param vehicleId The vehicle ID to unpark
     * @return Unparking result with fee information
     */
    CompletableFuture<UnparkingResult> unparkVehicle(String vehicleId);
    
    /**
     * Get parking lot status
     * @param parkingLotId Parking lot ID
     * @return Parking lot status
     */
    CompletableFuture<ParkingLotStatus> getParkingLotStatus(String parkingLotId);
    
    /**
     * Get available slots by vehicle type
     * @param vehicleType The type of vehicle
     * @return List of available slots
     */
    CompletableFuture<List<ParkingSlot>> getAvailableSlots(String vehicleType);
    
    /**
     * Get parking lot by ID
     * @param id Parking lot ID
     * @return Parking lot if found
     */
    CompletableFuture<ParkingLot> getParkingLot(String id);
    
    /**
     * Result class for unparking operation
     */
    class UnparkingResult {
        private final boolean success;
        private final double fee;
        private final String message;
        
        public UnparkingResult(boolean success, double fee, String message) {
            this.success = success;
            this.fee = fee;
            this.message = message;
        }
        
        public boolean isSuccess() { return success; }
        public double getFee() { return fee; }
        public String getMessage() { return message; }
    }
    
    /**
     * Status class for parking lot
     */
    class ParkingLotStatus {
        private final int totalSlots;
        private final int occupiedSlots;
        private final int availableSlots;
        private final double occupancyRate;
        
        public ParkingLotStatus(int totalSlots, int occupiedSlots, int availableSlots, double occupancyRate) {
            this.totalSlots = totalSlots;
            this.occupiedSlots = occupiedSlots;
            this.availableSlots = availableSlots;
            this.occupancyRate = occupancyRate;
        }
        
        public int getTotalSlots() { return totalSlots; }
        public int getOccupiedSlots() { return occupiedSlots; }
        public int getAvailableSlots() { return availableSlots; }
        public double getOccupancyRate() { return occupancyRate; }
    }
}
