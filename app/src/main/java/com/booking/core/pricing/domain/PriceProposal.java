package com.booking.core.pricing.domain;

import com.booking.core.shared.domain.Money;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** 
 * A Price plus  the reason behind it. Every strategy and guardrails that changes the price
 * adds a note, so the final explanation is build up automatically.
 * Immutable: each step
 * returns a new proposal.
 */
public record PriceProposal(Money price,List<String> notes) {

    public PriceProposal{
        Objects.requireNonNull(price,"price");
        if(price.isZero()){
            throw new IllegalArgumentException("A price proposal must be greater than zero");
        }
        notes = List.copyOf(notes);
    }

    public static PriceProposal of(Money price,String note)
    {
        return new PriceProposal(price, List.of(note));
    }
    public PriceProposal adjustedTo(Money newPrice,String note)
    {
        List<String> updated = new ArrayList<>(notes);
        updated.add(note);
        return new PriceProposal(newPrice, updated);
    }

    public String explanation(){
        return String.join(" ",notes);
    }
    
}
