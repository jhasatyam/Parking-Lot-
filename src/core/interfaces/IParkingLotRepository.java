package core.interfaces;

import models.ParkingLot;
import models.ParkingSlot;
import models.Vehicle;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for parking lot data operations
 * Follows Repository Pattern for data access abstraction
 */
public interface IParkingLotRepository {
    
    /**
     * Save parking lot
     * @param parkingLot The parking lot to save
     * @return Saved parking lot
     */
    ParkingLot save(ParkingLot parkingLot);
    
    /**
     * Find parking lot by ID
     * @param id Parking lot ID
     * @return Optional containing parking lot if found
     */
    Optional<ParkingLot> findById(String id);
    
    /**
     * Find all parking lots
     * @return List of all parking lots
     */
    List<ParkingLot> findAll();
    
    /**
     * Find available slots by vehicle type
     * @param vehicleType The type of vehicle
     * @return List of available slots
     */
    List<ParkingSlot> findAvailableSlotsByVehicleType(String vehicleType);
    
    /**
     * Find parking slot by vehicle ID
     * @param vehicleId The vehicle ID
     * @return Optional containing parking slot if found
     */
    Optional<ParkingSlot> findSlotByVehicleId(String vehicleId);
    
    /**
     * Update parking slot
     * @param parkingSlot The parking slot to update
     * @return Updated parking slot
     */
    ParkingSlot updateSlot(ParkingSlot parkingSlot);
    
    /**
     * Delete parking lot
     * @param id Parking lot ID to delete
     */
    void deleteById(String id);
}
