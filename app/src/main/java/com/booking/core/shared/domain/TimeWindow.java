package com.booking.core.shared.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record TimeWindow(Instant from,Instant to) {
    
    public TimeWindow {
        Objects.requireNonNull(from,"from");
        Objects.requireNonNull(to,"to");
        if(!to.isAfter(from))
        {
            throw new IllegalArgumentException("A time window must end after it starts: " + from + " to " + to);
        }
    }
    public boolean contains(Instant instant)
    {
        return !instant.isBefore(from) && instant.isBefore(to);
    }

    public Duration length()
    {
        return Duration.between(from, to);
    }
}
