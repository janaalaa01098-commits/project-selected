package decorator;

import model.TravelPackage;

public abstract class PackageDecorator implements TravelPackage {
    protected final TravelPackage wrapped;

    protected PackageDecorator(TravelPackage wrapped) { this.wrapped = wrapped; }

    @Override public String getName() { return wrapped.getName(); }
    @Override public String getDescription() { return wrapped.getDescription(); }
    @Override public double getPrice() { return wrapped.getPrice(); }
}