package commands;

public enum Input {
    CREATE,
    UNPARK_VEHICLE,
    DISPLAY_VEHICLE_TYPE_FREE_COUNT,
    PARK_VEHICLE,
    EXIT;

    public String toString() {
        return name().toLowerCase();
    }
}

