package com.booking.core.fares.domain;

import com.booking.core.shared.domain.Cabin;
import com.booking.core.shared.domain.Money;

import java.lang.foreign.Linker.Option;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record BestOffer(
    Itinerary itinerary,
    Cabin cabin,
    String fareBrand,
    FareOffer winner,
    List<FareOffer> alternatives
) 
{
    public BestOffer{
        Objects.requireNonNull(itinerary,"itinerary");
        Objects.requireNonNull(cabin,"cabin");
        Objects.requireNonNull(fareBrand,"fareBrand");
        Objects.requireNonNull(winner,"winner");
        alternatives = List.copyOf(alternatives);
    }

    /** How much cheaper the winner is than the runner-up, if there is one and it costs at as much. */
    public Optional<Money> cheaperThanNextBestBy()
    {
        if (alternatives.isEmpty())
        {
            return Optional.empty();
        }
        Money next = alternatives.get(0).total();
        return next.compareTo(winner.total())>=0? Optional.of(next.minus(winner.total())) : Optional.empty();
    }
    
}
