package singleton;

import factory.AccommodationFactory;
import factory.TravelPackageFactory;
import decorator.*;
import model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookingManager {
    private static BookingManager instance;
    private final List<Booking> bookings = new ArrayList<>();
    private int nextId = 1;

    private BookingManager() {}

    public static synchronized BookingManager getInstance() {
        if (instance == null) instance = new BookingManager();
        return instance;
    }

    public TravelPackage buildPackage(PackageType type, boolean insurance, boolean transfer, boolean meals) {
        TravelPackage p = TravelPackageFactory.create(type);          // Factory
        if (insurance) p = new TravelInsuranceDecorator(p);           // Decorator
        if (transfer)  p = new AirportTransferDecorator(p);
        if (meals)     p = new MealPlanDecorator(p);
        return p;
    }

    public double calculateTotal(TravelPackage p, Accommodation a, int nights) {
        double subtotal = p.getPrice() + a.getPricePerNight() * nights;
        return subtotal - subtotal * UserProfileManager.getInstance().getDiscountRate();
    }

    public Booking createBooking(String from, String to, String date, PackageType pkgType,
                                 AccommodationType accType, int nights,
                                 boolean insurance, boolean transfer, boolean meals) {
        if (isBlank(from) || isBlank(to) || isBlank(date))
            throw new IllegalArgumentException("Please fill in From, To and Date.");
        if (nights < 1)
            throw new IllegalArgumentException("Nights must be at least 1.");

        UserProfileManager users = UserProfileManager.getInstance();
        TravelPackage p = buildPackage(pkgType, insurance, transfer, meals);
        Accommodation a = AccommodationFactory.create(accType);       // Factory

        double subtotal = p.getPrice() + a.getPricePerNight() * nights;
        double discount = subtotal * users.getDiscountRate();
        double total = subtotal - discount;

        Booking b = new Booking(nextId++, users.getProfile().getName(), from.trim(), to.trim(),
                date.trim(), p, a, nights, discount, total);
        bookings.add(b);
        users.getProfile().addLoyaltyPoints((int) (total / 10));
        return b;
    }

    public boolean cancelBooking(int id) {
        for (Booking b : bookings) {
            if (b.getId() == id) {
                bookings.remove(b);
                UserProfileManager.getInstance().getProfile().removeLoyaltyPoints((int) (b.getTotal() / 10));
                return true;
            }
        }
        return false;
    }

    public List<Booking> getBookings() { return Collections.unmodifiableList(bookings); }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
