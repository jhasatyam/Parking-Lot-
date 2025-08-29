package models;

import enums.VehicleType;

public class Truck extends Vehicle {
    private static final double HOURLY_RATE = 50.0;

    public Truck(String id, String reg_number) {
        super(id, reg_number, VehicleType.TRUCK);
    }

    @Override
    public double getHourlyRate() {
        return HOURLY_RATE;
    }
}
