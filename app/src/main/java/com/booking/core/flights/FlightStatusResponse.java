package com.booking.core.flights;

public record FlightStatusResponse(String flightNumber, String status, String departureTime, String arrivalTime,
    String DepartureAirport, String ArrivalAirport , String LegId
) {
    public FlightStatusResponse {
        if (flightNumber == null || flightNumber.isEmpty()) {
            throw new IllegalArgumentException("Flight number cannot be null or empty");
        }
        if (status == null || status.isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        if (departureTime == null || departureTime.isEmpty()) {
            throw new IllegalArgumentException("Departure time cannot be null or empty");
        }
        if (arrivalTime == null || arrivalTime.isEmpty()) {
            throw new IllegalArgumentException("Arrival time cannot be null or empty");
        }
    }
}

