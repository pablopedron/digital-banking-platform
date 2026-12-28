package com.example.banking.customer;

import java.net.URI;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@ConditionalOnProperty(name = "banking.demo.customers.enabled", havingValue = "true")
public class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    public record Registration(String name, String email) {}

    @PostMapping
    public ResponseEntity<Customer> register(@RequestBody Registration request) {
        try {
            return service.register(request.name(), request.email())
                    .map(customer -> ResponseEntity.created(URI.create("/api/customers/" + customer.id()))
                            .body(customer))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> find(@PathVariable UUID id) {
        return ResponseEntity.of(service.findById(id));
    }
}
