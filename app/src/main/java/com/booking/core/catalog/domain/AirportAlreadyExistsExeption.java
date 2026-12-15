package com.booking.core.catalog.domain;


import com.booking.core.shared.domain.AirportCode;

public class AirportAlreadyExistsExeption extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    public AirportAlreadyExistsExeption(AirportCode code) {
        super("An airport with code " + code + " already exists");
        this.code = code.value();
    }

    public String code()
    {
        return code;
    }

    
}
