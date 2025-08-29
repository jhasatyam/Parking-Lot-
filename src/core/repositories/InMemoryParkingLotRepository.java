package core.repositories;

import core.interfaces.IParkingLotRepository;
import models.ParkingLot;
import models.ParkingSlot;
import models.Vehicle;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * In-memory implementation of parking lot repository
 * Thread-safe implementation using ConcurrentHashMap and ReadWriteLock
 */
public class InMemoryParkingLotRepository implements IParkingLotRepository {
    
    private final Map<String, ParkingLot> parkingLots = new ConcurrentHashMap<>();
    private final Map<String, ParkingSlot> vehicleSlotMap = new ConcurrentHashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    
    @Override
    public ParkingLot save(ParkingLot parkingLot) {
        lock.writeLock().lock();
        try {
            parkingLots.put(parkingLot.getId(), parkingLot);
            return parkingLot;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    @Override
    public Optional<ParkingLot> findById(String id) {
        lock.readLock().lock();
        try {
            return Optional.ofNullable(parkingLots.get(id));
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public List<ParkingLot> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(parkingLots.values());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public List<ParkingSlot> findAvailableSlotsByVehicleType(String vehicleType) {
        lock.readLock().lock();
        try {
            return parkingLots.values().stream()
                    .flatMap(parkingLot -> parkingLot.getParkingSpace().getAllSlots().stream())
                    .filter(slot -> slot.isEmpty() && slot.getParkingSlotType().name().equals(vehicleType))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    @Override
    public Optional<ParkingSlot> findSlotByVehicleId(String vehicleId) {
        return Optional.ofNullable(vehicleSlotMap.get(vehicleId));
    }
    
    @Override
    public ParkingSlot updateSlot(ParkingSlot parkingSlot) {
        lock.writeLock().lock();
        try {
            // Update vehicle-slot mapping if vehicle is parked
            if (parkingSlot.getVehicle() != null) {
                vehicleSlotMap.put(parkingSlot.getVehicle().getId(), parkingSlot);
            } else {
                // Remove mapping if vehicle is unparked
                vehicleSlotMap.values().removeIf(slot -> slot.getId().equals(parkingSlot.getId()));
            }
            return parkingSlot;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    @Override
    public void deleteById(String id) {
        lock.writeLock().lock();
        try {
            ParkingLot parkingLot = parkingLots.remove(id);
            if (parkingLot != null) {
                // Clean up vehicle-slot mappings
                parkingLot.getParkingSpace().getAllSlots().stream()
                        .filter(slot -> slot.getVehicle() != null)
                        .forEach(slot -> vehicleSlotMap.remove(slot.getVehicle().getId()));
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
}
