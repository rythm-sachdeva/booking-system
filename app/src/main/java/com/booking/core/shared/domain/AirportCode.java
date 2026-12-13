package com.booking.core.shared.domain;

import java.util.regex.Pattern;
import java.util.Objects;

public record AirportCode(String value) {

    private static final Pattern FORMAT = Pattern.compile("[A-z]{3}");

    public AirportCode {
        Objects.requireNonNull(value,"value");
        if(!FORMAT.matcher(value).matches()){
            throw new IllegalArgumentException("Invalid IATA airport code: '" + value + "'");
        }
    }
    public static AirportCode of(String value)
    {
        return new AirportCode(value);
    }
    
    @Override
    public String toString()
    {
        return value;
    }
    
    
}
