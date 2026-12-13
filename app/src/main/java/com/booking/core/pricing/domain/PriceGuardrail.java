package com.booking.core.pricing.domain;



@FunctionalInterface
public class PriceGuardrail {
    
    PriceProposal apply(PriceProposal proposal,PricingContext context);
}
