package com.booking.core.catalog.domain;

import com.booking.core.shared.domain.AirportCode;

/** No airport exists with the given code. */
public class AirportNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    public AirportNotFoundException(AirportCode code) {
        super("No airport with code " + code);
        this.code = code.value();
    }

    public String code() {
        return code;
    }
}
