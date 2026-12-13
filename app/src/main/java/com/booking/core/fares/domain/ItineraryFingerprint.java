package com.booking.core.fares.domain;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;


public final class ItineraryFingerprint {
    
    static final String RECIPE_VERSION = "v1";

    private ItineraryFingerprint(){

    }

    public static String of(Itinerary itinerary){
        StringBuilder canonical = new StringBuilder(RECIPE_VERSION);
        for (Segment s : itinerary.segments()){
            canonical.append('|')
                    .append(s.airline().value()).append(':').append(normaliseFlightNumber(s.flightNumber()))
                    .append(':').append(s.origin().value()).append('>').append(s.destination().value())
                    .append('@').append(s.departsAt().getEpochSecond());
                
        }
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        }catch(NoSuchAlgorithmException e)
        {
            throw new IllegalStateException("SHA-256 is required by the Java platform",e);
        }
    }

    static String normaliseFlightNumber(String raw)
    {
        return raw.trim().toUpperCase(Locale.ROOT).replaceFirst("^0(?=.)","");
    }
}
