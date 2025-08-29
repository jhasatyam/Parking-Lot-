package commands;

import services.ParkingLotManager;

public class CreateParkingLotCommand implements Command {
    public void execute(String[] args) {

        // Random Testing;
        ParkingLotManager parkingLotManager = ParkingLotManager.getInstance();
        parkingLotManager.addParkingLot("ABC_DEF");

    }
}
