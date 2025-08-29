import core.config.ParkingLotConfig;
import core.interfaces.IParkingService;
import core.interfaces.IVehicleFactory;
import models.Vehicle;
import enums.VehicleType;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

public class Main {
    public static void main(String[] args) {
        try {
            // Get configuration
            ParkingLotConfig config = ParkingLotConfig.getInstance();
            IParkingService parkingService = config.getParkingService();
            IVehicleFactory vehicleFactory = config.getVehicleFactory();
            Scanner scanner = new Scanner(System.in);
            
            System.out.println("=== Modern Parking Lot System ===");
            System.out.println("Commands: create, park, unpark, status, slots, exit");
            
            boolean running = true;
            while (running) {
                System.out.print("> ");
                String input = scanner.nextLine().trim();
                
                if (input.isEmpty()) continue;
                
                try {
                    processCommand(input, parkingService, vehicleFactory);
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
                }
            }
            
            // Cleanup
            config.shutdown();
            scanner.close();
            
        } catch (Exception e) {
            System.err.println("Failed to initialize system: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void processCommand(String input, IParkingService parkingService, IVehicleFactory vehicleFactory) {
        String[] parts = input.split("\\s+");
        String command = parts[0].toLowerCase();
        
        switch (command) {
            case "create":
                handleCreateParkingLot(parts, parkingService);
                break;
            case "park":
                handleParkVehicle(parts, parkingService, vehicleFactory);
                break;
            case "unpark":
                handleUnparkVehicle(parts, parkingService);
                break;
            case "status":
                handleGetStatus(parts, parkingService);
                break;
            case "slots":
                handleGetAvailableSlots(parts, parkingService);
                break;
            case "exit":
                System.out.println("Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Unknown command: " + command);
                printHelp();
        }
    }
    
    private static void handleCreateParkingLot(String[] parts, IParkingService parkingService) {
        if (parts.length < 4) {
            System.out.println("Usage: create <id> <floors> <slotsPerFloor>");
            return;
        }
        
        String id = parts[1];
        int floors = Integer.parseInt(parts[2]);
        int slotsPerFloor = Integer.parseInt(parts[3]);
        
        System.out.println("Creating parking lot...");
        parkingService.createParkingLot(id, floors, slotsPerFloor)
            .thenAccept(parkingLot -> {
                if (parkingLot != null) {
                    System.out.println("Parking lot created successfully: " + parkingLot.getId());
                } else {
                    System.out.println("Failed to create parking lot");
                }
            })
            .exceptionally(throwable -> {
                System.err.println("Error creating parking lot: " + throwable.getMessage());
                return null;
            });
    }
    
    private static void handleParkVehicle(String[] parts, IParkingService parkingService, IVehicleFactory vehicleFactory) {
        if (parts.length < 4) {
            System.out.println("Usage: park <type> <id> <licensePlate>");
            return;
        }
        
        try {
            VehicleType type = VehicleType.valueOf(parts[1].toUpperCase());
            String id = parts[2];
            String licensePlate = parts[3];
            
            Vehicle vehicle = vehicleFactory.createVehicle(type, id, licensePlate);
            
            System.out.println("Parking vehicle...");
            parkingService.parkVehicle(vehicle)
                .thenAccept(slot -> {
                    if (slot != null) {
                        System.out.println("Vehicle parked successfully in slot: " + slot.getId());
                    } else {
                        System.out.println("No available slots for vehicle type: " + type);
                    }
                })
                .exceptionally(throwable -> {
                    System.err.println("Error parking vehicle: " + throwable.getMessage());
                    return null;
                });
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid vehicle type. Available types: BIKE, CAR, TRUCK");
        }
    }
    
    private static void handleUnparkVehicle(String[] parts, IParkingService parkingService) {
        if (parts.length < 2) {
            System.out.println("Usage: unpark <vehicleId>");
            return;
        }
        
        String vehicleId = parts[1];
        
        System.out.println("Unparking vehicle...");
        parkingService.unparkVehicle(vehicleId)
            .thenAccept(result -> {
                if (result.isSuccess()) {
                    System.out.println(result.getMessage());
                } else {
                    System.out.println("Failed to unpark: " + result.getMessage());
                }
            })
            .exceptionally(throwable -> {
                System.err.println("Error unparking vehicle: " + throwable.getMessage());
                return null;
            });
    }
    
    private static void handleGetStatus(String[] parts, IParkingService parkingService) {
        if (parts.length < 2) {
            System.out.println("Usage: status <parkingLotId>");
            return;
        }
        
        String parkingLotId = parts[1];
        
        System.out.println("Getting parking lot status...");
        parkingService.getParkingLotStatus(parkingLotId)
            .thenAccept(status -> {
                System.out.println("=== Parking Lot Status ===");
                System.out.println("Total Slots: " + status.getTotalSlots());
                System.out.println("Occupied: " + status.getOccupiedSlots());
                System.out.println("Available: " + status.getAvailableSlots());
                System.out.printf("Occupancy Rate: %.2f%%\n", status.getOccupancyRate() * 100);
            })
            .exceptionally(throwable -> {
                System.err.println("Error getting status: " + throwable.getMessage());
                return null;
            });
    }
    
    private static void handleGetAvailableSlots(String[] parts, IParkingService parkingService) {
        if (parts.length < 2) {
            System.out.println("Usage: slots <vehicleType>");
            return;
        }
        
        String vehicleType = parts[1];
        
        System.out.println("Getting available slots...");
        parkingService.getAvailableSlots(vehicleType)
            .thenAccept(slots -> {
                System.out.println("Available " + vehicleType + " slots: " + slots.size());
                slots.forEach(slot -> 
                    System.out.println("  - Slot " + slot.getId() + " on floor " + slot.getParkingSlotType()));
            })
            .exceptionally(throwable -> {
                System.err.println("Error getting slots: " + throwable.getMessage());
                return null;
            });
    }
    
    private static void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  create <id> <floors> <slotsPerFloor> - Create new parking lot");
        System.out.println("  park <type> <id> <licensePlate> - Park a vehicle");
        System.out.println("  unpark <vehicleId> - Unpark a vehicle");
        System.out.println("  status <parkingLotId> - Get parking lot status");
        System.out.println("  slots <vehicleType> - Get available slots");
        System.out.println("  exit - Exit the application");
    }
}