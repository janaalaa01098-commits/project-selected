package decorator;

import model.TravelPackage;

public class MealPlanDecorator extends PackageDecorator {
    public MealPlanDecorator(TravelPackage p) { super(p); }
    @Override public String getDescription() { return wrapped.getDescription() + " + Full Meal Plan"; }
    @Override public double getPrice() { return wrapped.getPrice() + 120.0; }
}
