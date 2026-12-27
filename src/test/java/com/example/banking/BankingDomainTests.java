package com.example.banking;

import com.example.banking.account.Account;
import com.example.banking.customer.Customer;
import com.example.banking.money.Money;
import com.example.banking.transfer.Transfer;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankingDomainTests {
    private final UUID customerId = UUID.randomUUID();
    private final UUID sourceId = UUID.randomUUID();
    private final UUID targetId = UUID.randomUUID();

    @Test
    void moneyUsesExactCents() {
        assertEquals(new BigDecimal("10.50"), Money.eur("10.5").amount());
        assertEquals(new BigDecimal("0.30"), Money.eur("0.10").amount().add(Money.eur("0.20").amount()));
        assertEquals(Money.eur("1.23"), Money.eur("1.230"));
    }

    @Test
    void rejectsUnsupportedAmountsAndCurrencies() {
        assertThrows(IllegalArgumentException.class, () -> Money.eur("1.001"));
        assertThrows(IllegalArgumentException.class, () -> Money.eur("-0.01"));
        assertThrows(IllegalArgumentException.class, () -> Money.eur("10000000000000000.00"));
        assertThrows(IllegalArgumentException.class, () -> new Money(BigDecimal.ONE, "USD"));
        assertEquals(new BigDecimal("9999999999999999.99"), Money.eur("9999999999999999.99").amount());
    }

    @Test
    void normalizesCustomerDetails() {
        var customer = new Customer(customerId, " Demo User ", " DEMO@EXAMPLE.TEST ");
        assertEquals("Demo User", customer.name());
        assertEquals("demo@example.test", customer.email());
        assertThrows(IllegalArgumentException.class, () -> new Customer(customerId, " ", "demo@example.test"));
    }

    @Test
    void allowsZeroBalanceButNotZeroTransfer() {
        assertEquals(Money.eur("0.00"), new Account(sourceId, customerId, Money.eur("0")).balance());
        assertThrows(IllegalArgumentException.class, () -> transfer(sourceId, targetId, "0"));
    }

    @Test
    void rejectsSelfTransfer() {
        assertThrows(IllegalArgumentException.class, () -> transfer(sourceId, sourceId, "5"));
    }

    @Test
    void acceptsPositiveTransferBetweenDistinctAccounts() {
        assertEquals(Money.eur("5.00"), transfer(sourceId, targetId, "5").amount());
    }

    private Transfer transfer(UUID source, UUID target, String amount) {
        return new Transfer(UUID.randomUUID(), source, target, Money.eur(amount), Instant.EPOCH);
    }
}
