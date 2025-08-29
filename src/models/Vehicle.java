package models;

import enums.VehicleType;

public abstract class Vehicle {
    protected String reg_number;
    protected String id;
    protected VehicleType vehicleType;

    public Vehicle(String id, String reg_number, VehicleType vehicleType) {
        this.id = id;
        this.reg_number = reg_number;
        this.vehicleType = vehicleType;
    }

    public String getId() {
        return id;
    }

    public String getRegNumber() {
        return reg_number;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public abstract double getHourlyRate();
}
