package com.example.banking.customer;

import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

public final class JdbcCustomerRepository implements CustomerRepository {
    private final JdbcTemplate jdbc;

    public JdbcCustomerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean insert(Customer customer) {
        // The unique email constraint resolves concurrent registrations atomically.
        return jdbc.update("""
                INSERT INTO customers (id, name, email) VALUES (?, ?, ?)
                ON CONFLICT (email) DO NOTHING
                """, customer.id(), customer.name(), customer.email()) == 1;
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return jdbc.query("SELECT id, name, email FROM customers WHERE id = ?",
                (rs, row) -> new Customer(rs.getObject("id", UUID.class),
                        rs.getString("name"), rs.getString("email")), id)
                .stream().findFirst();
    }
}
