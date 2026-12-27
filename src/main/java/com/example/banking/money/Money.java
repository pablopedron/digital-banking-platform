package com.example.banking.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999999.99");

    public Money {
        Objects.requireNonNull(amount, "Amount is required");
        if (!"EUR".equals(currency)) {
            throw new IllegalArgumentException("Only EUR is supported");
        }
        if (amount.signum() < 0 || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("Amount is outside the supported range");
        }
        try {
            amount = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Amount must be exact to cents", exception);
        }
    }

    public static Money eur(String amount) {
        return new Money(new BigDecimal(amount), "EUR");
    }

    public void requirePositive() {
        if (amount.signum() == 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
