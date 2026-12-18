package model;

public class Resort implements Accommodation {
    @Override public String getType() { return "Resort"; }
    @Override public String getDescription() { return "All-inclusive beachfront resort"; }
    @Override public double getPricePerNight() { return 250.0; }
}
