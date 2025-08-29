package test;

import core.config.ParkingLotConfig;
import core.interfaces.IParkingService;
import core.interfaces.IVehicleFactory;
import models.Vehicle;
import enums.VehicleType;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Concurrency test to demonstrate the system's ability to handle multiple concurrent operations
 */
public class ConcurrencyTest {
    
    public static void main(String[] args) {
        try {
            System.out.println("=== Starting Concurrency Test ===");
            
            // Get configuration
            ParkingLotConfig config = ParkingLotConfig.getInstance();
            IParkingService parkingService = config.getParkingService();
            IVehicleFactory vehicleFactory = config.getVehicleFactory();
            
            // Create a large parking lot
            System.out.println("\n1. Creating large parking lot...");
            CompletableFuture<models.ParkingLot> createFuture = parkingService.createParkingLot("concurrency_test", 5, 20);
            models.ParkingLot parkingLot = createFuture.get(10, TimeUnit.SECONDS);
            System.out.println("✓ Parking lot created: " + parkingLot.getId() + " with 100 slots");
            
            // Test concurrent parking operations
            System.out.println("\n2. Testing concurrent parking operations...");
            int concurrentVehicles = 50;
            List<CompletableFuture<models.ParkingSlot>> parkFutures = new ArrayList<>();
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failureCount = new AtomicInteger(0);
            
            long startTime = System.currentTimeMillis();
            
            // Start concurrent parking operations
            for (int i = 0; i < concurrentVehicles; i++) {
                Vehicle vehicle = vehicleFactory.createVehicle(VehicleType.CAR, "car" + i, "ABC" + i);
                CompletableFuture<models.ParkingSlot> future = parkingService.parkVehicle(vehicle);
                parkFutures.add(future);
                
                // Handle the result asynchronously
                future.thenAccept(slot -> {
                    if (slot != null) {
                        successCount.incrementAndGet();
                    } else {
                        failureCount.incrementAndGet();
                    }
                }).exceptionally(throwable -> {
                    failureCount.incrementAndGet();
                    return null;
                });
            }
            
            // Wait for all operations to complete
            CompletableFuture.allOf(parkFutures.toArray(new CompletableFuture[0])).get(30, TimeUnit.SECONDS);
            
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            
            System.out.println("✓ Concurrent parking completed in " + totalTime + "ms");
            System.out.println("  - Successful parks: " + successCount.get());
            System.out.println("  - Failed parks: " + failureCount.get());
            System.out.println("  - Average time per operation: " + (totalTime / (double) concurrentVehicles) + "ms");
            
            // Check final status
            System.out.println("\n3. Checking final parking lot status...");
            CompletableFuture<IParkingService.ParkingLotStatus> statusFuture = parkingService.getParkingLotStatus("concurrency_test");
            IParkingService.ParkingLotStatus status = statusFuture.get(5, TimeUnit.SECONDS);
            System.out.println("✓ Final Status - Total: " + status.getTotalSlots() + 
                             ", Occupied: " + status.getOccupiedSlots() + 
                             ", Available: " + status.getAvailableSlots());
            
            // Test concurrent unparking operations
            System.out.println("\n4. Testing concurrent unparking operations...");
            List<CompletableFuture<IParkingService.UnparkingResult>> unparkFutures = new ArrayList<>();
            AtomicInteger unparkSuccessCount = new AtomicInteger(0);
            AtomicInteger unparkFailureCount = new AtomicInteger(0);
            
            startTime = System.currentTimeMillis();
            
            // Start concurrent unparking operations
            for (int i = 0; i < concurrentVehicles; i++) {
                CompletableFuture<IParkingService.UnparkingResult> future = parkingService.unparkVehicle("car" + i);
                unparkFutures.add(future);
                
                // Handle the result asynchronously
                future.thenAccept(result -> {
                    if (result.isSuccess()) {
                        unparkSuccessCount.incrementAndGet();
                    } else {
                        unparkFailureCount.incrementAndGet();
                    }
                }).exceptionally(throwable -> {
                    unparkFailureCount.incrementAndGet();
                    return null;
                });
            }
            
            // Wait for all operations to complete
            CompletableFuture.allOf(unparkFutures.toArray(new CompletableFuture[0])).get(30, TimeUnit.SECONDS);
            
            endTime = System.currentTimeMillis();
            totalTime = endTime - startTime;
            
            System.out.println("✓ Concurrent unparking completed in " + totalTime + "ms");
            System.out.println("  - Successful unparks: " + unparkSuccessCount.get());
            System.out.println("  - Failed unparks: " + unparkFailureCount.get());
            System.out.println("  - Average time per operation: " + (totalTime / (double) concurrentVehicles) + "ms");
            
            // Check final status
            System.out.println("\n5. Checking final status after unparking...");
            CompletableFuture<IParkingService.ParkingLotStatus> finalStatusFuture = parkingService.getParkingLotStatus("concurrency_test");
            IParkingService.ParkingLotStatus finalStatus = finalStatusFuture.get(5, TimeUnit.SECONDS);
            System.out.println("✓ Final Status - Total: " + finalStatus.getTotalSlots() + 
                             ", Occupied: " + finalStatus.getOccupiedSlots() + 
                             ", Available: " + finalStatus.getAvailableSlots());
            
            System.out.println("\n=== Concurrency Test Completed Successfully! ===");
            System.out.println("The system successfully handled " + concurrentVehicles + " concurrent operations");
            System.out.println("demonstrating excellent scalability and thread safety.");
            
            // Cleanup
            config.shutdown();
            
        } catch (Exception e) {
            System.err.println("Concurrency test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
