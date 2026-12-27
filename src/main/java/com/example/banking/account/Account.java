package com.example.banking.account;

import com.example.banking.money.Money;
import java.util.Objects;
import java.util.UUID;

public record Account(UUID id, UUID customerId, Money balance) {
    public Account {
        Objects.requireNonNull(id, "Account ID is required");
        Objects.requireNonNull(customerId, "Customer ID is required");
        Objects.requireNonNull(balance, "Balance is required");
    }
}
