package com.booking.core.catalog.domain;

import com.booking.core.shared.domain.AirportCode;
import com.booking.core.shared.domain.TimeWindow;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

/**
 * An airport we can search to or from.
 *
 * <p>The time zone is the behaviour that matters: users and provider queries talk about a
 * local travel date ("20 December at DEL"), while flights are stored as exact instants.
 * localDay() converts one into the other, and is why this module exists at all.
 */
public record Airport(AirportCode code,String name,String city,ZoneId timeZone) {
    
    public static final int MAX_TEXT_LENGTH = 100;

    public Airport{
        Objects.requireNonNull(code,"code");
        Objects.requireNonNull(timeZone,"timeZone");
        name = requireText("name",name);
        city = requireText("city",city);
        if(timeZone.getRules().isFixedOffset()){
            throw new IllegalArgumentException(
                "timeZone muat be a region such as Asia/Kolkata not a fixed offset " + timeZone
            );
        }
    }
    /**
     * The exact span of time covered by a local calendar date at this airport. Usually 24
     * hours, but 23 or 25 on a day when daylight saving starts or ends.
     */
    public TimeWindow localDay(LocalDate date)
    {
        return new TimeWindow(date.atStartOfDay(timeZone).toInstant(), date.plusDays(1).atStartOfDay(timeZone).toInstant());
    }

    private static String requireText(String field,String value)
    {
        Objects.requireNonNull(value,field);
        String trimmed = value.strip();
        if(trimmed.isEmpty()){
            throw new IllegalArgumentException(field + " must not be blank");
        }
        if(trimmed.length() > MAX_TEXT_LENGTH){
            throw new IllegalArgumentException(field + " must be at most "+ MAX_TEXT_LENGTH+ " characters");
        }
        return trimmed;
    }


}
