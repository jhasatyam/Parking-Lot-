package core.services;

import core.interfaces.IParkingService;
import core.interfaces.IParkingLotRepository;
import core.interfaces.IParkingStrategy;
import core.strategies.NearestSlotStrategy;
import models.ParkingLot;
import models.ParkingSlot;
import models.Vehicle;
import services.TicketManager;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.ReadWriteLock;

/**
 * Main parking service implementation
 * Handles all parking operations with proper concurrency control
 * Follows Service Layer Pattern and uses async operations for scalability
 */
public class ParkingService implements IParkingService {
    
    private final IParkingLotRepository repository;
    private final IParkingStrategy parkingStrategy;
    private final TicketManager ticketManager;
    private final ExecutorService executorService;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    
    public ParkingService(IParkingLotRepository repository) {
        this.repository = repository;
        this.parkingStrategy = new NearestSlotStrategy();
        this.ticketManager = TicketManager.getTicketManagerInstance();
        this.executorService = Executors.newFixedThreadPool(10); // Configurable thread pool
    }
    
    @Override
    public CompletableFuture<ParkingLot> createParkingLot(String id, int floors, int slotsPerFloor) {
        return CompletableFuture.supplyAsync(() -> {
            lock.writeLock().lock();
            try {
                ParkingLot parkingLot = new ParkingLot(id);
                
                // Add floors and slots
                for (int i = 0; i < floors; i++) {
                    parkingLot.addParkingFloor(String.valueOf(i));
                    for (int j = 0; j < slotsPerFloor; j++) {
                        // Distribute slot types across floors
                        String slotId = String.valueOf(j);
                        if (j < slotsPerFloor * 0.6) { // 60% car slots
                            parkingLot.addParkingSlot(String.valueOf(i), 
                                new models.ParkingSlot(slotId, enums.ParkingSlotType.CAR));
                        } else if (j < slotsPerFloor * 0.9) { // 30% truck slots
                            parkingLot.addParkingSlot(String.valueOf(i), 
                                new models.ParkingSlot(slotId, enums.ParkingSlotType.TRUCK));
                        } else { // 10% bike slots
                            parkingLot.addParkingSlot(String.valueOf(i), 
                                new models.ParkingSlot(slotId, enums.ParkingSlotType.BIKE));
                        }
                    }
                }
                
                return repository.save(parkingLot);
            } finally {
                lock.writeLock().unlock();
            }
        }, executorService);
    }
    
    @Override
    public CompletableFuture<ParkingSlot> parkVehicle(Vehicle vehicle) {
        return CompletableFuture.supplyAsync(() -> {
            lock.writeLock().lock();
            try {
                // Find available slots for the vehicle type
                List<ParkingSlot> availableSlots = repository.findAvailableSlotsByVehicleType(
                    vehicle.getVehicleType().name());
                
                if (availableSlots.isEmpty()) {
                    return null;
                }
                
                // Use strategy to find best slot
                ParkingSlot selectedSlot = parkingStrategy.findBestSlot(vehicle, availableSlots);
                
                if (selectedSlot != null && selectedSlot.parkVehicle(vehicle)) {
                    // Update repository
                    repository.updateSlot(selectedSlot);
                    return selectedSlot;
                }
                
                return null;
            } finally {
                lock.writeLock().unlock();
            }
        }, executorService);
    }
    
    @Override
    public CompletableFuture<UnparkingResult> unparkVehicle(String vehicleId) {
        return CompletableFuture.supplyAsync(() -> {
            lock.writeLock().lock();
            try {
                // Find the slot where vehicle is parked
                var slotOpt = repository.findSlotByVehicleId(vehicleId);
                
                if (slotOpt.isEmpty()) {
                    return new UnparkingResult(false, 0.0, "Vehicle not found in parking lot");
                }
                
                ParkingSlot slot = slotOpt.get();
                Vehicle vehicle = slot.unparkVehicle();
                
                if (vehicle != null) {
                    // Calculate fee based on time spent
                    double fee = calculateParkingFee(vehicle);
                    
                    // Update repository
                    repository.updateSlot(slot);
                    
                    return new UnparkingResult(true, fee, 
                        "Vehicle unparked successfully. Fee: $" + fee);
                }
                
                return new UnparkingResult(false, 0.0, "Failed to unpark vehicle");
            } finally {
                lock.writeLock().unlock();
            }
        }, executorService);
    }
    
    @Override
    public CompletableFuture<ParkingLotStatus> getParkingLotStatus(String parkingLotId) {
        return CompletableFuture.supplyAsync(() -> {
            lock.readLock().lock();
            try {
                var parkingLotOpt = repository.findById(parkingLotId);
                if (parkingLotOpt.isEmpty()) {
                    return new ParkingLotStatus(0, 0, 0, 0.0);
                }
                
                ParkingLot parkingLot = parkingLotOpt.get();
                List<ParkingSlot> allSlots = parkingLot.getAllSlots();
                
                int totalSlots = allSlots.size();
                int occupiedSlots = (int) allSlots.stream().filter(slot -> !slot.isEmpty()).count();
                int availableSlots = totalSlots - occupiedSlots;
                double occupancyRate = totalSlots > 0 ? (double) occupiedSlots / totalSlots : 0.0;
                
                return new ParkingLotStatus(totalSlots, occupiedSlots, availableSlots, occupancyRate);
            } finally {
                lock.readLock().unlock();
            }
        }, executorService);
    }
    
    @Override
    public CompletableFuture<List<ParkingSlot>> getAvailableSlots(String vehicleType) {
        return CompletableFuture.supplyAsync(() -> {
            lock.readLock().lock();
            try {
                return repository.findAvailableSlotsByVehicleType(vehicleType);
            } finally {
                lock.readLock().unlock();
            }
        }, executorService);
    }
    
    @Override
    public CompletableFuture<ParkingLot> getParkingLot(String id) {
        return CompletableFuture.supplyAsync(() -> {
            lock.readLock().lock();
            try {
                return repository.findById(id).orElse(null);
            } finally {
                lock.readLock().unlock();
            }
        }, executorService);
    }
    
    private double calculateParkingFee(Vehicle vehicle) {
        // This would typically calculate based on time spent
        // For now, return a base rate
        return vehicle.getHourlyRate();
    }
    
    public void shutdown() {
        executorService.shutdown();
    }
}
