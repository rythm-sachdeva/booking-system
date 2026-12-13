package com.booking.core.shared.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** A 2-character IATA airline code. Digits are allowed: IndiGo is 6E */
public record AirlineCode(String value) {
    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9]{2}");
    
    public AirlineCode{
        Objects.requireNonNull(value,"value");
        if (!FORMAT.matcher(value).matches())
        {
            throw new IllegalArgumentException("Invalid IATA airline code: '" + value + "'");
        }
    }
    public static AirlineCode of(String value)
    {
        return new AirlineCode(value);
    }
    @Override
    public String toString()
    {
        return value;
    }
    
}
