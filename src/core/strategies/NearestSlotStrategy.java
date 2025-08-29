package core.strategies;

import core.interfaces.IParkingStrategy;
import models.ParkingSlot;
import models.Vehicle;
import java.util.List;
import java.util.Comparator;

/**
 * Strategy implementation for finding the nearest available parking slot
 * Follows Strategy Pattern implementation
 */
public class NearestSlotStrategy implements IParkingStrategy {
    
    @Override
    public ParkingSlot findBestSlot(Vehicle vehicle, List<ParkingSlot> availableSlots) {
        if (availableSlots == null || availableSlots.isEmpty()) {
            return null;
        }
        
        // Find the slot with the lowest ID (assuming IDs are sequential and represent distance)
        return availableSlots.stream()
                .filter(slot -> slot.isCompatibleWith(vehicle.getVehicleType()))
                .min(Comparator.comparing(ParkingSlot::getId))
                .orElse(null);
    }
    
    @Override
    public String getStrategyName() {
        return "NearestSlot";
    }
}
