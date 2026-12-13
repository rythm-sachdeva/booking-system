package com.booking.core.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;


public record Money(BigDecimal amount,Currency currency) implements Comparable<Money> {
    
    private static final int SCALE = 3;

    public Money{
        Objects.requireNonNull(amount,"amount");
        Objects.requireNonNull(currency,"currency");
        if(amount.signum() < 0){
            throw new IllegalArgumentException("Money cannot be negative: " + amount);
        }
        amount = amount.setScale(SCALE,RoundingMode.HALF_UP);
    }
    public static Money of(String amount,String currencyCode)
    {
        return new Money(new BigDecimal(amount),Currency.getInstance(currencyCode));
    }
    public boolean isZero()
    {
        return amount.signum() ==0;
    }
    public Money times(BigDecimal factor){
        return new Money(amount.multiply(factor),currency);
    }

    /** Difference this - other, fails if the result would be negative */
    public Money minus(Money other)
    {
        return new Money(amount.subtract(other.amount),currency);
    }

    /** Rounds to the nearest multiple of step (halves round up) */
    public Money roundToMultipleOf(BigDecimal step){
        if (step.signum()<=0)
        {
            throw new IllegalArgumentException("Rounding step must be positive: "+step);
        }
        BigDecimal steps = amount.divide(step,0,RoundingMode.HALF_UP);
        return new Money(steps.multiply(step),currency);
    }
    
    @Override
    public int compareTo(Money other)
    {
        requireSameCurrency(other);
        return amount.compareTo(other.amount);
    }
    private void requireSameCurrency(Money other){
        if(!currency.equals(other.currency)){
            throw new IllegalArgumentException("Cannot combine "+ currency.getCurrencyCode() + " with " + other.currency.getCurrencyCode());
        }
    }
    @Override
    public String toString()
    {
        return currency.getCurrencyCode() + " " + amount.stripTrailingZeros().toPlainString();
    }
    
}
