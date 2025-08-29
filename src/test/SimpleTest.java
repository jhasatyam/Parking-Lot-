package test;

import core.config.ParkingLotConfig;
import core.interfaces.IParkingService;
import core.interfaces.IVehicleFactory;
import models.Vehicle;
import enums.VehicleType;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Simple test class to verify the parking lot system functionality
 */
public class SimpleTest {
    
    public static void main(String[] args) {
        try {
            System.out.println("=== Starting Simple Test ===");
            
            // Get configuration
            ParkingLotConfig config = ParkingLotConfig.getInstance();
            IParkingService parkingService = config.getParkingService();
            IVehicleFactory vehicleFactory = config.getVehicleFactory();
            
            // Test 1: Create parking lot
            System.out.println("\n1. Creating parking lot...");
            CompletableFuture<models.ParkingLot> createFuture = parkingService.createParkingLot("test_lot", 2, 5);
            models.ParkingLot parkingLot = createFuture.get(5, TimeUnit.SECONDS);
            System.out.println("✓ Parking lot created: " + parkingLot.getId());
            
            // Test 2: Park a car
            System.out.println("\n2. Parking a car...");
            Vehicle car = vehicleFactory.createVehicle(VehicleType.CAR, "car001", "ABC123");
            CompletableFuture<models.ParkingSlot> parkFuture = parkingService.parkVehicle(car);
            models.ParkingSlot slot = parkFuture.get(5, TimeUnit.SECONDS);
            System.out.println("✓ Car parked in slot: " + slot.getId());
            
            // Test 3: Check status
            System.out.println("\n3. Checking parking lot status...");
            CompletableFuture<IParkingService.ParkingLotStatus> statusFuture = parkingService.getParkingLotStatus("test_lot");
            IParkingService.ParkingLotStatus status = statusFuture.get(5, TimeUnit.SECONDS);
            System.out.println("✓ Status - Total: " + status.getTotalSlots() + 
                             ", Occupied: " + status.getOccupiedSlots() + 
                             ", Available: " + status.getAvailableSlots());
            
            // Test 4: Unpark the car
            System.out.println("\n4. Unparking the car...");
            CompletableFuture<IParkingService.UnparkingResult> unparkFuture = parkingService.unparkVehicle("car001");
            IParkingService.UnparkingResult result = unparkFuture.get(5, TimeUnit.SECONDS);
            System.out.println("✓ Unpark result: " + result.getMessage());
            
            // Test 5: Check final status
            System.out.println("\n5. Checking final status...");
            CompletableFuture<IParkingService.ParkingLotStatus> finalStatusFuture = parkingService.getParkingLotStatus("test_lot");
            IParkingService.ParkingLotStatus finalStatus = finalStatusFuture.get(5, TimeUnit.SECONDS);
            System.out.println("✓ Final Status - Total: " + finalStatus.getTotalSlots() + 
                             ", Occupied: " + finalStatus.getOccupiedSlots() + 
                             ", Available: " + finalStatus.getAvailableSlots());
            
            System.out.println("\n=== All Tests Passed! ===");
            
            // Cleanup
            config.shutdown();
            
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
