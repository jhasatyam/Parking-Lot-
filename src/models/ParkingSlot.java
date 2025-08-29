package models;

import enums.ParkingSlotType;
import enums.VehicleType;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ParkingSlot {
    private final String id;
    private volatile boolean isEmpty = true;
    private volatile Vehicle vehicle;
    private final ParkingSlotType parkingSlotType;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public ParkingSlot(String id, ParkingSlotType parkingSlotType) {
        this.id = id;
        this.parkingSlotType = parkingSlotType;
    }

    public String getId() {
        return id;
    }

    public boolean isEmpty() {
        lock.readLock().lock();
        try {
            return isEmpty;
        } finally {
            lock.readLock().unlock();
        }
    }

    public ParkingSlotType getParkingSlotType() {
        return parkingSlotType;
    }

    public boolean parkVehicle(Vehicle vehicle) {
        lock.writeLock().lock();
        try {
            if (isEmpty && parkingSlotType.canAccommodate(vehicle.getVehicleType())) {
                this.isEmpty = false;
                this.vehicle = vehicle;
                return true;
            }
            return false;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Vehicle unparkVehicle() {
        lock.writeLock().lock();
        try {
            if (!isEmpty) {
                Vehicle parkedVehicle = this.vehicle;
                this.vehicle = null;
                this.isEmpty = true;
                return parkedVehicle;
            }
            return null;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Vehicle getVehicle() {
        lock.readLock().lock();
        try {
            return vehicle;
        } finally {
            lock.readLock().unlock();
        }
    }

    public boolean isCompatibleWith(VehicleType vehicleType) {
        return parkingSlotType.canAccommodate(vehicleType);
    }
}
