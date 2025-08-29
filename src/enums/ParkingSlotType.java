package enums;

import models.Vehicle;

public enum ParkingSlotType {
    BIKE(1),
    CAR(2),
    TRUCK(3);

    private final int size;

    ParkingSlotType(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }

    public boolean canAccommodate(VehicleType vehicleType) {
        switch (this) {
            case BIKE:
                return vehicleType == VehicleType.BIKE;
            case CAR:
                return vehicleType == VehicleType.CAR || vehicleType == VehicleType.BIKE;
            case TRUCK:
                return vehicleType == VehicleType.TRUCK || vehicleType == VehicleType.CAR || vehicleType == VehicleType.BIKE;
            default:
                return false;
        }
    }
}
