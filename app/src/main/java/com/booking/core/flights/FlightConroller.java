package com.booking.core.flights;


import java.time.Instant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping ("/api/v1/flights")
public class FlightConroller {

    @GetMapping ("/ping")
    public FlightStatusResponse checkAvaiablilityEngine(
        @RequestParam(defaultValue = "DEL-BOM") String route
    )
    {
        return new FlightStatusResponse(
            "AI-202",
            "ON TIME",
            Instant.now().toString(),
            Instant.now().plusSeconds(7200).toString(),
            "DEL",
            "BOM",
            "LEG-123"
        );
    }
}
