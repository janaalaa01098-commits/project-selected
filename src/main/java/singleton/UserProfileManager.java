package singleton;

import model.*;

public class UserProfileManager {
    private static UserProfileManager instance;
    private final UserProfile profile = new UserProfile();

    private UserProfileManager() {}

    public static synchronized UserProfileManager getInstance() {
        if (instance == null) instance = new UserProfileManager();
        return instance;
    }

    public UserProfile getProfile() { return profile; }

    public void updateProfile(String name, String email, PackageType pkg, AccommodationType acc) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be empty.");
        profile.setName(name.trim());
        profile.setEmail(email == null ? "" : email.trim());
        profile.setPreferredPackage(pkg);
        profile.setPreferredAccommodation(acc);
    }

    // 500+ points = 5% off, 1000+ points = 10% off
    public double getDiscountRate() {
        int p = profile.getLoyaltyPoints();
        if (p >= 1000) return 0.10;
        if (p >= 500) return 0.05;
        return 0.0;
    }
}
