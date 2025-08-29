package models;

import services.TicketManager;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ParkingLot {
    private final String id;
    private final ParkingSpace parkingSpace;
    private final TicketManager ticketManager;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public ParkingLot(String id) {
        this.id = id;
        this.parkingSpace = new ParkingSpace();
        this.ticketManager = TicketManager.getTicketManagerInstance();
    }

    public String getId() {
        return id;
    }

    public ParkingSpace getParkingSpace() {
        return parkingSpace;
    }

    public void addParkingSlot(String floor_id, ParkingSlot parkingSlot) {
        lock.writeLock().lock();
        try {
            this.parkingSpace.addParkingSlot(floor_id, parkingSlot);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void addParkingFloor(String floor_id) {
        lock.writeLock().lock();
        try {
            this.parkingSpace.addParkingFloor(floor_id);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean parkVehicle(Vehicle vehicle) {
        lock.writeLock().lock();
        try {
            ParkingSlot parkingSlot = parkingSpace.nearestParkingSlot(vehicle);
            if (parkingSlot == null) {
                return false;
            } else {
                boolean parked = parkingSlot.parkVehicle(vehicle);
                if (parked) {
                    ticketManager.generateTicket(vehicle);
                    return true;
                }
                return false;
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Vehicle unParkVehicle(String vehicleId) {
        lock.writeLock().lock();
        try {
            ParkingSlot parkingSlot = parkingSpace.getVehicleParkingSlot(vehicleId);
            if (parkingSlot == null) {
                return null;
            } else {
                return parkingSlot.unparkVehicle();
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<ParkingSlot> getAllSlots() {
        lock.readLock().lock();
        try {
            return parkingSpace.getAllSlots();
        } finally {
            lock.readLock().unlock();
        }
    }
}
