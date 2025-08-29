package core.config;

import core.interfaces.IParkingLotRepository;
import core.interfaces.IParkingService;
import core.interfaces.IVehicleFactory;
import core.repositories.InMemoryParkingLotRepository;
import core.services.ParkingService;
import core.factories.VehicleFactory;

/**
 * Configuration class for dependency injection
 * Follows Dependency Injection Pattern for loose coupling
 */
public class ParkingLotConfig {
    
    private static ParkingLotConfig instance;
    private final IParkingLotRepository repository;
    private final IParkingService parkingService;
    private final IVehicleFactory vehicleFactory;
    
    private ParkingLotConfig() {
        // Initialize dependencies
        this.repository = new InMemoryParkingLotRepository();
        this.parkingService = new ParkingService(repository);
        this.vehicleFactory = new VehicleFactory();
    }
    
    public static synchronized ParkingLotConfig getInstance() {
        if (instance == null) {
            instance = new ParkingLotConfig();
        }
        return instance;
    }
    
    public IParkingLotRepository getRepository() {
        return repository;
    }
    
    public IParkingService getParkingService() {
        return parkingService;
    }
    
    public IVehicleFactory getVehicleFactory() {
        return vehicleFactory;
    }
    
    public void shutdown() {
        if (parkingService instanceof core.services.ParkingService) {
            ((core.services.ParkingService) parkingService).shutdown();
        }
    }
}
