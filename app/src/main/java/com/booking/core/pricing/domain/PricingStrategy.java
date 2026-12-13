package com.booking.core.pricing.domain;

import java.util.Optional;

/**
 * 
 * Strategy pattern: one way of choosing a price. Selected at runtime by
 * pricing_policy.strategy_code.
 * 
 * <p>Returns empty when the strategy has no basis for a recommendation(for example, no competitor data). "No advice" is an honest answer; investing a number is not.
 */
public interface PricingStrategy {
    
    String code();

    Optional<PriceProposal> propose(PricingContext context)
}
