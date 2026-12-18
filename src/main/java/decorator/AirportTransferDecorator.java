package decorator;

import model.TravelPackage;

public class AirportTransferDecorator extends PackageDecorator {
    public AirportTransferDecorator(TravelPackage p) { super(p); }
    @Override public String getDescription() { return wrapped.getDescription() + " + Airport Transfer"; }
    @Override public double getPrice() { return wrapped.getPrice() + 50.0; }
}
