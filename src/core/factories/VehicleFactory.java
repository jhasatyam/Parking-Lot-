package core.factories;

import core.interfaces.IVehicleFactory;
import models.Bike;
import models.Car;
import models.Truck;
import models.Vehicle;
import enums.VehicleType;

/**
 * Concrete implementation of vehicle factory
 * Follows Factory Pattern for vehicle creation
 */
public class VehicleFactory implements IVehicleFactory {
    
    @Override
    public Vehicle createVehicle(VehicleType type, String id, String licensePlate) {
        switch (type) {
            case BIKE:
                return new Bike(id, licensePlate);
            case CAR:
                return new Car(id, licensePlate);
            case TRUCK:
                return new Truck(id, licensePlate);
            default:
                throw new IllegalArgumentException("Unsupported vehicle type: " + type);
        }
    }
    
    @Override
    public boolean canCreate(VehicleType type) {
        return type != null;
    }
}
