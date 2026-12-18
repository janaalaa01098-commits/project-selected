package factory;

import model.*;

public class TravelPackageFactory {
    private TravelPackageFactory() {}

    public static TravelPackage create(PackageType type) {
        switch (type) {
            case LUXURY -> {
                return new LuxuryPackage();
            }
            case ADVENTURE -> {
                return new AdventurePackage();
            }
            case CULTURAL -> {
                return new CulturalPackage();
            }
            default -> throw new IllegalArgumentException("Unknown package type: " + type);
        }
    }
}
