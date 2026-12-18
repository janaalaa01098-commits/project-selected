package factory;

import model.*;

public class AccommodationFactory {
    private AccommodationFactory() {}

    public static Accommodation create(AccommodationType type) {
        switch (type) {
            case HOTEL -> {
                return new Hotel();
            }
            case HOSTEL -> {
                return new Hostel();
            }
            case RESORT -> {
                return new Resort();
            }
            default -> throw new IllegalArgumentException("Unknown accommodation type: " + type);
        }
    }
}