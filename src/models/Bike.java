package models;

import enums.VehicleType;

public class Bike extends Vehicle {
    private static final double HOURLY_RATE = 10.0;

    public Bike(String id, String reg_number) {
        super(id, reg_number, VehicleType.BIKE);
    }

    @Override
    public double getHourlyRate() {
        return HOURLY_RATE;
    }
}
