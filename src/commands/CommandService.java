package commands;

import java.util.ArrayList;
import java.util.HashMap;


public class CommandService {
    private Command command;
    private final HashMap<Input, Command> commandHashMap = new HashMap<>();
    public Parser parser;
     public CommandService()
     {
         commandHashMap.put(Input.CREATE, new CreateParkingLotCommand());
         commandHashMap.put(Input.DISPLAY_VEHICLE_TYPE_FREE_COUNT, new DisplayVehicleTypeFreeSlotCommand());
         commandHashMap.put(Input.PARK_VEHICLE, new ParkVehicleCommand());
         commandHashMap.put(Input.UNPARK_VEHICLE, new UnparkVehicleCommand());
         commandHashMap.put(Input.EXIT, new ExitCommand());
     }

    public void execute(String input) {
        String[] inputParts = input.split(",");
        Command command = commandHashMap.get(Input.valueOf(inputParts[0]));
        command.execute(inputParts);
    }
}
