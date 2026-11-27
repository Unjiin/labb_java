package org.example;

public class PremiumRental extends RentalRequest {
    public PremiumRental(String clientSurname, String carModel, int rentalDays) {
        super(clientSurname, carModel, rentalDays);
    }

    @Override
    public String getType() {
        return "премиум";
    }

    @Override
    public int calculateCost() {
        return getRentalDays() * 4000;
    }
}
