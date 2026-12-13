package com.booking.core.fares.domain;

import com.booking.core.shared.domain.AirportCode;

import java.time.Instant;
import java.util.List;


/**
 * The physical journey: one or more connected flight legs, independent of who sells it.
 * Maps to the itinerary and itinerary_segment tables.
 *
 * <p>The constructor enforces what the database cannot easily check: each leg must start
 * where the previous one ended, and no later than it arrives.
 */
public record Itinerary(List<Segment> segments) {
    public Itinerary {
        segments = List.copyOf(segments);
        if(segments.isEmpty())
        {
            throw new IllegalArgumentException("An itiinerary needs at least one segment");
        }
        for(int i=1;i<segments.size();i++)
        {
            Segment previous = segments.get(i-1);
            Segment next = segments.get(i);
            if(!previous.destination().equals(next.origin()))
            {
                throw new IllegalArgumentException(
                        "Segments do not connect: leg " + i + " ends at " + previous.destination()
                                + " but leg " + (i + 1) + " starts at " + next.origin());
            }
            if (next.departsAt().isBefore(previous.arrivesAt())) {
                throw new IllegalArgumentException("Leg " + (i + 1) + " departs before leg " + i + " arrives");
            }

        }

    }

    public static Itinerary direct(Segment segment){
        return new Itinerary(List.of(segment));
    }
    public AirportCode origin()
    {
        return segments.get(0).origin();
    }
    
    public AirportCode destination() {
        return segments.get(segments.size() - 1).destination();
    }

    public Instant departsAt() {
        return segments.get(0).departsAt();
    }

    public Instant arrivesAt() {
        return segments.get(segments.size() - 1).arrivesAt();
    }

    public int stops() {
        return segments.size() - 1;
    }

    /** Stable identity used to recognise the same journey across providers. */
    public String fingerprint() {
        return ItineraryFingerprint.of(this);
    }

    
}
