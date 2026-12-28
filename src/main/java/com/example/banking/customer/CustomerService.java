package com.example.banking.customer;

import java.util.Optional;
import java.util.UUID;

public final class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Optional<Customer> register(String name, String email) {
        var customer = new Customer(UUID.randomUUID(), name, email);
        return repository.insert(customer) ? Optional.of(customer) : Optional.empty();
    }

    public Optional<Customer> findById(UUID id) {
        return repository.findById(id);
    }
}
