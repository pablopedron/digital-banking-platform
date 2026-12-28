package com.example.banking.customer;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record Customer(UUID id, String name, String email) {
    private static final Pattern EMAIL = Pattern.compile("[a-z0-9_+%-]+(?:\\.[a-z0-9_+%-]+)*@[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+");

    public Customer {
        Objects.requireNonNull(id, "Customer ID is required");
        if (name == null || email == null) {
            throw new IllegalArgumentException("Name and email are required");
        }
        name = name.strip();
        email = email.strip().toLowerCase(Locale.ROOT);
        if (name.isBlank() || name.length() > 120 || name.codePoints().anyMatch(Character::isISOControl)
                || email.length() > 254 || !EMAIL.matcher(email).matches() || email.indexOf('@') > 64) {
            throw new IllegalArgumentException("Invalid customer name or email");
        }
    }
}
