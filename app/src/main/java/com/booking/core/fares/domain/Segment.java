package com.booking.core.fares.domain;

import com.booking.core.shared.domain.AirlineCode;
import com.booking.core.shared.domain.AirportCode;

import java.time.Instant;
import java.util.Objects;

/** One flight leg */
public record Segment(
    AirlineCode airline,
    String flightNumber,
    AirportCode origin,
    AirportCode destination,
    Instant departsAt,
    Instant arrivesAt
) {

    public Segment{
        Objects.requireNonNull(airline, "airline");
        Objects.requireNonNull(flightNumber, "flightNumber");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(departsAt, "departsAt");
        Objects.requireNonNull(arrivesAt, "arrivesAt");
        if (flightNumber.isBlank()) {
            throw new IllegalArgumentException("flightNumber must not be blank");
        }
        if (origin.equals(destination)) {
            throw new IllegalArgumentException("Segment origin and destination are both " + origin);
        }
        if (!arrivesAt.isAfter(departsAt)) {
            throw new IllegalArgumentException("Segment arrives (" + arrivesAt + ") before it departs (" + departsAt + ")");
        }
    }
    
}
