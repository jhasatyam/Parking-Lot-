package models;

import enums.VehicleType;

public class Car extends Vehicle {
    private static final double HOURLY_RATE = 20.0;

    public Car(String id, String reg_number) {
        super(id, reg_number, VehicleType.CAR);
    }

    @Override
    public double getHourlyRate() {
        return HOURLY_RATE;
    }
}
