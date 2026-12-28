package com.example.banking.customer;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTests {
    private final CustomerService service = new CustomerService(new MemoryRepository());
    private final CustomerController controller = new CustomerController(service);

    @Test
    void registersAndFindsNormalizedCustomer() {
        var customer = service.register(" Demo User ", " DEMO@EXAMPLE.TEST ").orElseThrow();
        assertEquals("Demo User", customer.name());
        assertEquals("demo@example.test", customer.email());
        assertEquals(customer, service.findById(customer.id()).orElseThrow());
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> service.register(null, "demo@example.test"));
        assertThrows(IllegalArgumentException.class, () -> service.register(" ", "demo@example.test"));
        assertThrows(IllegalArgumentException.class, () -> service.register("a".repeat(121), "demo@example.test"));
        assertThrows(IllegalArgumentException.class, () -> service.register("Demo", null));
        for (String email : new String[]{"invalid", "x@", "x..y@example.test", "x@y-.test", "x y@example.test"}) {
            assertThrows(IllegalArgumentException.class, () -> service.register("Demo", email));
        }
    }

    @Test
    void duplicateNormalizedEmailReturnsConflict() {
        service.register("Demo", "demo@example.test").orElseThrow();
        var result = controller.register(new CustomerController.Registration("Other", " DEMO@EXAMPLE.TEST "));
        assertEquals(409, result.getStatusCode().value());
        assertNull(result.getBody());
    }

    @Test
    void controllerReturnsCreationLocationAndLookup() {
        var result = controller.register(new CustomerController.Registration("Demo", "demo@example.test"));
        assertEquals(201, result.getStatusCode().value());
        var customer = result.getBody();
        assertNotNull(customer);
        assertEquals("/api/customers/" + customer.id(), result.getHeaders().getLocation().toString());
        assertEquals(customer, controller.find(customer.id()).getBody());
        assertEquals(404, controller.find(UUID.randomUUID()).getStatusCode().value());
    }

    @Test
    void controllerRejectsInvalidInput() {
        assertEquals(400, controller.register(new CustomerController.Registration("Demo", "invalid"))
                .getStatusCode().value());
    }

    private static final class MemoryRepository implements CustomerRepository {
        private final Map<UUID, Customer> customers = new HashMap<>();

        @Override
        public boolean insert(Customer customer) {
            if (customers.values().stream().anyMatch(c -> c.email().equals(customer.email()))) {
                return false;
            }
            customers.put(customer.id(), customer);
            return true;
        }

        @Override
        public Optional<Customer> findById(UUID id) {
            return Optional.ofNullable(customers.get(id));
        }
    }
}
