package com.example.banking.customer;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record Customer(UUID id, String name, String email) {
    public Customer {
        Objects.requireNonNull(id, "Customer ID is required");
        name = Objects.requireNonNull(name, "Name is required").strip();
        email = Objects.requireNonNull(email, "Email is required").strip().toLowerCase(Locale.ROOT);
        if (name.isBlank() || name.length() > 120 || email.isBlank() || email.length() > 254) {
            throw new IllegalArgumentException("Invalid customer name or email length");
        }
    }
}
