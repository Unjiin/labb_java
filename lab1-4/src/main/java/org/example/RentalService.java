package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class RentalService {
    private final Set<RentalRequest> acceptedRequests = new LinkedHashSet<>();

    public boolean addRequest(RentalRequest request) {
        return acceptedRequests.add(request);
    }

    public List<RentalRequest> getAcceptedRequests() {
        return List.copyOf(acceptedRequests);
    }

    public int calculateTotalRevenue(List<RentalRequest> requests) {
        return requests.stream()
                .mapToInt(RentalRequest::calculateCost)
                .sum();
    }

    public Map<String, List<RentalRequest>> groupByType(List<RentalRequest> requests) {
        Map<String, List<RentalRequest>> groupedRequests = new TreeMap<>();
        for (RentalRequest request : requests) {
            groupedRequests.computeIfAbsent(request.getType(), key -> new ArrayList<>())
                    .add(request);
        }
        return groupedRequests;
    }

    public List<RentalRequest> sortByCost(List<RentalRequest> requests) {
        Comparator<RentalRequest> comparator = Comparator
                .comparingInt(RentalRequest::calculateCost)
                .reversed()
                .thenComparing(RentalRequest::getClientSurname);

        return requests.stream()
                .sorted(comparator)
                .toList();
    }

    public Map<String, Integer> calculateDaysByClient(List<RentalRequest> requests) {
        Map<String, Integer> daysByClient = new TreeMap<>();
        for (RentalRequest request : requests) {
            daysByClient.merge(request.getClientSurname(), request.getRentalDays(), Integer::sum);
        }
        return daysByClient;
    }
}
