package decorator;

import model.TravelPackage;

public class TravelInsuranceDecorator extends PackageDecorator {
    public TravelInsuranceDecorator(TravelPackage p) { super(p); }
    @Override public String getDescription() { return wrapped.getDescription() + " + Travel Insurance"; }
    @Override public double getPrice() { return wrapped.getPrice() + 80.0; }
}
