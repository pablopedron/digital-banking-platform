package com.example.banking.customer;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {
    boolean insert(Customer customer);
    Optional<Customer> findById(UUID id);
}
