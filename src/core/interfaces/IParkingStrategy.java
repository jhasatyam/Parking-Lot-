package core.interfaces;

import models.ParkingSlot;
import models.Vehicle;
import java.util.List;

/**
 * Strategy interface for different parking algorithms
 * Follows Strategy Pattern for flexible parking slot selection
 */
public interface IParkingStrategy {
    
    /**
     * Find the best available parking slot for a vehicle
     * @param vehicle The vehicle to park
     * @param availableSlots List of available parking slots
     * @return The selected parking slot or null if none available
     */
    ParkingSlot findBestSlot(Vehicle vehicle, List<ParkingSlot> availableSlots);
    
    /**
     * Get the strategy name for identification
     * @return Strategy name
     */
    String getStrategyName();
}
