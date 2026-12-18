package model;

public class Booking {
    private final int id;
    private final String customerName;
    private final String flightFrom;
    private final String flightTo;
    private final String date;
    private final TravelPackage travelPackage;
    private final Accommodation accommodation;
    private final int nights;
    private final double discount;
    private final double total;

    public Booking(int id, String customerName, String flightFrom, String flightTo, String date,
                   TravelPackage travelPackage, Accommodation accommodation, int nights,
                   double discount, double total) {
        this.id = id;
        this.customerName = customerName;
        this.flightFrom = flightFrom;
        this.flightTo = flightTo;
        this.date = date;
        this.travelPackage = travelPackage;
        this.accommodation = accommodation;
        this.nights = nights;
        this.discount = discount;
        this.total = total;
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getFlightFrom() { return flightFrom; }
    public String getFlightTo() { return flightTo; }
    public String getDate() { return date; }
    public TravelPackage getTravelPackage() { return travelPackage; }
    public Accommodation getAccommodation() { return accommodation; }
    public int getNights() { return nights; }
    public double getDiscount() { return discount; }
    public double getTotal() { return total; }
}
