package org.example;

public class TruckRental extends RentalRequest {
    private final int mileage;

    public TruckRental(String clientSurname, String carModel, int rentalDays, int mileage) {
        super(clientSurname, carModel, rentalDays);
        if (mileage < 0) {
            throw new IllegalArgumentException("Пробег не может быть отрицательным");
        }
        this.mileage = mileage;
    }

    public int getMileage() {
        return mileage;
    }

    @Override
    public String getType() {
        return "грузовая";
    }

    @Override
    public int calculateCost() {
        return getRentalDays() * 2500 + mileage * 20;
    }
}
