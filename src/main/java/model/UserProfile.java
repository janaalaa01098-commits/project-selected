package model;

public class UserProfile {
    private String name = "Guest";
    private String email = "";
    private PackageType preferredPackage = PackageType.CULTURAL;
    private AccommodationType preferredAccommodation = AccommodationType.HOTEL;
    private int loyaltyPoints = 0;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public PackageType getPreferredPackage() { return preferredPackage; }
    public void setPreferredPackage(PackageType p) { this.preferredPackage = p; }
    public AccommodationType getPreferredAccommodation() { return preferredAccommodation; }
    public void setPreferredAccommodation(AccommodationType a) { this.preferredAccommodation = a; }
    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void addLoyaltyPoints(int points) { this.loyaltyPoints += points; }
    public void removeLoyaltyPoints(int points) { this.loyaltyPoints = Math.max(0, loyaltyPoints - points); }
}
