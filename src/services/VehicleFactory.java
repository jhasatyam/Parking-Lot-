package services;

import enums.VehicleType;
import models.Truck;
import models.Car;
import models.Bike;
import models.Vehicle;

import java.util.Objects;

/**
 * Legacy VehicleFactory - kept for backward compatibility
 * New code should use the modern VehicleFactory from core.factories package
 */
public class VehicleFactory {

    public static Vehicle getVehicle(String vehicleType, String reg_number) {
        if (Objects.equals(vehicleType, VehicleType.TRUCK.toString())) {
            return new Truck("legacy_" + reg_number, reg_number);
        } else if (Objects.equals(vehicleType, VehicleType.CAR.toString())) {
            return new Car("legacy_" + reg_number, reg_number);
        } else if (Objects.equals(vehicleType, VehicleType.BIKE.toString())) {
            return new Bike("legacy_" + reg_number, reg_number);
        }
        return null;
    }
}
