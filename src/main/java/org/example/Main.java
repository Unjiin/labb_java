package org.example;

public class Main {
    public static void main(String[] args) {
        RentalService rentalService = new RentalService();

        rentalService.addRequest(new EconomyRental("Орлов", "Kia Rio", 10));
        rentalService.addRequest(new PremiumRental("Белова", "BMW X5", 3));
        rentalService.addRequest(new TruckRental("Гусев", "ГАЗель", 2, 150));

        rentalService.addRequest(new PremiumRental("Орлов", "Kia Rio", 5));

        RentalReport rentalReport = new RentalReport(rentalService);
        System.out.print(rentalReport.build(rentalService.getAcceptedRequests()));
    }
}
