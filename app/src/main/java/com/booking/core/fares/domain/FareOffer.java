package com.booking.core.fares.domain;

import com.booking.core.shared.domain.Cabin;
import com.booking.core.shared.domain.Money;


import java.time.Instant;
import java.util.Objects;



public record FareOffer(
    String providerCode,
    Itinerary itinerary,
    Cabin cabin,
    String fareBrand,
    Money total,
    Money base,
    Integer checkedBagKg,
    Boolean refundable,
    Integer seatsLeft,
    Instant observedAt
){

    public FareOffer{
        Objects.requireNonNull(providerCode,"providerCode");
        Objects.requireNonNull(itinerary,"itinerary");
        Objects.requireNonNull(cabin,"cabin");
        Objects.requireNonNull(fareBrand,"fareBrand");
        Objects.requireNonNull(total,"total");
        Objects.requireNonNull(observedAt,"observedAt");
        if(providerCode.isBlank() || fareBrand.isBlank())
        {
            throw new IllegalArgumentException("providerCode and fareBrand must not be blank");
        }
        if (total.isZero())
        {
            throw new IllegalArgumentException("total must be greater than zero");
        }
        if (base != null) {
            if (!base.currency().equals(total.currency())) {
                throw new IllegalArgumentException("base and total must use the same currency");
            }
            if (base.compareTo(total) > 0) {
                throw new IllegalArgumentException("base fare cannot exceed the total");
            }
        }
        if (checkedBagKg != null && checkedBagKg < 0) {
            throw new IllegalArgumentException("checkedBagKg cannot be negative");
        }
        if (seatsLeft != null && seatsLeft < 0) {
            throw new IllegalArgumentException("seatsLeft cannot be negative");
        }
    }

    public String fingerprint() {
        return itinerary.fingerprint();
    }
    
}