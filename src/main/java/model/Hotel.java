package model;

public class Hotel implements Accommodation {
    @Override public String getType() { return "Hotel"; }
    @Override public String getDescription() { return "4-star hotel with breakfast included"; }
    @Override public double getPricePerNight() { return 120.0; }
}