package services;

import models.Ticket;
import models.Vehicle;

import java.util.HashMap;

public class TicketManager {

    private static TicketManager ticketManagerInstance;
    HashMap<String, Ticket> ticketVehicleMap = new HashMap<>();

    private TicketManager() {
    }

    public static TicketManager getTicketManagerInstance() {
        if (ticketManagerInstance == null) {
            ticketManagerInstance = new TicketManager();
        }
        return ticketManagerInstance;
    }


    public void generateTicket(Vehicle vehicle)
    {
        Ticket ticket = new Ticket(vehicle);
        ticketVehicleMap.put(vehicle.getId(), ticket);
    }
}
