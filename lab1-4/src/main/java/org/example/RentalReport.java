package org.example;

import java.util.List;

public class RentalReport {
    private final RentalService rentalService;

    public RentalReport(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    public String build(List<RentalRequest> requests) {
        String lineSeparator = System.lineSeparator();
        StringBuilder report = new StringBuilder();

        report.append("Принято заявок: ")
                .append(requests.size())
                .append(lineSeparator);
        report.append("Общая выручка: ")
                .append(rentalService.calculateTotalRevenue(requests))
                .append(" руб.")
                .append(lineSeparator);

        report.append(lineSeparator).append("Заявки по типу:").append(lineSeparator);
        rentalService.groupByType(requests).forEach((type, typeRequests) -> {
            report.append(type).append(':').append(lineSeparator);
            typeRequests.forEach(request -> appendRequest(report, request, lineSeparator));
        });

        report.append(lineSeparator).append("Заявки по убыванию стоимости:").append(lineSeparator);
        rentalService.sortByCost(requests)
                .forEach(request -> appendRequest(report, request, lineSeparator));

        report.append(lineSeparator).append("Дни аренды по клиентам:").append(lineSeparator);
        rentalService.calculateDaysByClient(requests).forEach((client, days) -> report
                .append(client)
                .append(": ")
                .append(days)
                .append(" дн.")
                .append(lineSeparator));

        return report.toString();
    }

    private void appendRequest(StringBuilder report, RentalRequest request, String lineSeparator) {
        report.append("- ")
                .append(request.getClientSurname())
                .append(", ")
                .append(request.getCarModel())
                .append(", ")
                .append(request.getType())
                .append(", ")
                .append(request.getRentalDays())
                .append(" дн. — ")
                .append(request.calculateCost())
                .append(" руб.")
                .append(lineSeparator);
    }
}
