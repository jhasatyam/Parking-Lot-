package models;

import enums.ParkingSlotType;
import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ParkingSpace {
    private final Integer DEFAULT_FLOOR_COUNT = 2;
    private final Integer DEFAULT_SLOT_COUNT = 4;
    private final HashMap<String, ArrayList<ParkingSlot>> parkingSpaceMap = new HashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public ParkingSpace() {
        for (int i = 0; i < DEFAULT_FLOOR_COUNT; i++) {
            ArrayList<ParkingSlot> parkingSlots = new ArrayList<>();
            for (int j = 0; j < DEFAULT_SLOT_COUNT; j++) {
                ParkingSlot parkingSlot = new ParkingSlot(String.valueOf(j), ParkingSlotType.TRUCK);
                parkingSlots.add(parkingSlot);
            }
            this.parkingSpaceMap.put(String.valueOf(i), parkingSlots);
        }
    }

    public void addParkingSlot(String id, ParkingSlot parkingSlot) {
        lock.writeLock().lock();
        try {
            this.parkingSpaceMap.get(id).add(parkingSlot);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void addParkingFloor(String id) {
        lock.writeLock().lock();
        try {
            this.parkingSpaceMap.put(id, new ArrayList<ParkingSlot>());
        } finally {
            lock.writeLock().unlock();
        }
    }

    public ParkingSlot getVehicleParkingSlot(String vehicleId) {
        lock.readLock().lock();
        try {
            for (Map.Entry<String, ArrayList<ParkingSlot>> entry : parkingSpaceMap.entrySet()) {
                ArrayList<ParkingSlot> parkingSlots = entry.getValue();
                for (ParkingSlot parkingSlot : parkingSlots) {
                    if (parkingSlot.getVehicle() != null && Objects.equals(parkingSlot.getVehicle().getId(), vehicleId)) {
                        return parkingSlot;
                    }
                }
            }
            return null;
        } finally {
            lock.readLock().unlock();
        }
    }

    public ParkingSlot nearestParkingSlot(Vehicle vehicle) {
        lock.readLock().lock();
        try {
            for(Map.Entry<String, ArrayList<ParkingSlot>> entry: parkingSpaceMap.entrySet()) {
                ArrayList<ParkingSlot> parkingSlots = entry.getValue();
                for(ParkingSlot parkingSlot: parkingSlots) {
                    if(parkingSlot.isEmpty() && parkingSlot.isCompatibleWith(vehicle.getVehicleType())) {
                        return parkingSlot;
                    }
                }
            }
            return null;
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<ParkingSlot> getAllSlots() {
        lock.readLock().lock();
        try {
            List<ParkingSlot> allSlots = new ArrayList<>();
            for (ArrayList<ParkingSlot> floorSlots : parkingSpaceMap.values()) {
                allSlots.addAll(floorSlots);
            }
            return allSlots;
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<ParkingSlot> getAvailableSlots() {
        lock.readLock().lock();
        try {
            List<ParkingSlot> availableSlots = new ArrayList<>();
            for (ArrayList<ParkingSlot> floorSlots : parkingSpaceMap.values()) {
                for (ParkingSlot slot : floorSlots) {
                    if (slot.isEmpty()) {
                        availableSlots.add(slot);
                    }
                }
            }
            return availableSlots;
        } finally {
            lock.readLock().unlock();
        }
    }
}
