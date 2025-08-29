package core.interfaces;

import models.Vehicle;
import enums.VehicleType;

/**
 * Factory interface for vehicle creation
 * Follows Factory Pattern for object creation
 */
public interface IVehicleFactory {
    
    /**
     * Create a vehicle of specified type
     * @param type The type of vehicle to create
     * @param id The vehicle ID
     * @param licensePlate The license plate number
     * @return Created vehicle
     */
    Vehicle createVehicle(VehicleType type, String id, String licensePlate);
    
    /**
     * Check if the factory can create the specified vehicle type
     * @param type The vehicle type to check
     * @return True if the factory can create this type
     */
    boolean canCreate(VehicleType type);
}
