package com.example.banking.transfer;

import com.example.banking.money.Money;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Transfer(UUID id, UUID sourceAccountId, UUID targetAccountId,
                       Money amount, Instant createdAt) {
    public Transfer {
        Objects.requireNonNull(id, "Transfer ID is required");
        Objects.requireNonNull(sourceAccountId, "Source account is required");
        Objects.requireNonNull(targetAccountId, "Target account is required");
        Objects.requireNonNull(amount, "Amount is required");
        Objects.requireNonNull(createdAt, "Creation time is required");
        if (sourceAccountId.equals(targetAccountId)) {
            throw new IllegalArgumentException("Source and target accounts must differ");
        }
        amount.requirePositive();
    }
}
