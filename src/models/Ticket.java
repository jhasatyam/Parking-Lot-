package models;

import java.util.Date;

public class Ticket {
    public Date entranceTime;
    Vehicle vehicle;

    public Ticket(Vehicle vehicle)
    {
        this.vehicle = vehicle;
        this.entranceTime = new Date();
    }
}
