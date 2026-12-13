package com.booking.core.pricing.domain;

import com.booking.core.shared.domain.Money;
import java.math.BigDecimal;


/** The stadard guardrails, as small functions */
public final class Guardrails {
    
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Guardrails()
    {

    }

    /** Never price below the flight's floor */
    public static PriceGuardrail fl
}
