package org.example;

public class EconomyRental extends RentalRequest {
    public EconomyRental(String clientSurname, String carModel, int rentalDays) {
        super(clientSurname, carModel, rentalDays);
    }

    @Override
    public String getType() {
        return "эконом";
    }

    @Override
    public int calculateCost() {
        int regularDays = Math.min(getRentalDays(), 7);
        int discountedDays = Math.max(getRentalDays() - 7, 0);
        return regularDays * 1500 + discountedDays * 1000;
    }
}
