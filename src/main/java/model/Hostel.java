package model;

public class Hostel implements Accommodation {
    @Override public String getType() { return "Hostel"; }
    @Override public String getDescription() { return "Budget-friendly shared rooms"; }
    @Override public double getPricePerNight() { return 35.0; }
}
