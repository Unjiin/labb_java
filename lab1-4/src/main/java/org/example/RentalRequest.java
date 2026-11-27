package org.example;

import java.util.Objects;

public abstract class RentalRequest {
    private final String clientSurname;
    private final String carModel;
    private final int rentalDays;

    protected RentalRequest(String clientSurname, String carModel, int rentalDays) {
        if (rentalDays <= 0) {
            throw new IllegalArgumentException("Срок аренды должен быть больше нуля");
        }

        this.clientSurname = clientSurname;
        this.carModel = carModel;
        this.rentalDays = rentalDays;
    }

    public String getClientSurname() {
        return clientSurname;
    }

    public String getCarModel() {
        return carModel;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    @Override
    public final boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof RentalRequest other)) {
            return false;
        }
        return Objects.equals(clientSurname, other.clientSurname)
                && Objects.equals(carModel, other.carModel);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(clientSurname, carModel);
    }

    public abstract String getType();

    public abstract int calculateCost();
}
