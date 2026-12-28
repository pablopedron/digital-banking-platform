package com.example.banking.customer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "banking.demo.customers.enabled", havingValue = "true")
class CustomerConfiguration {
    @Bean
    CustomerRepository customerRepository(JdbcTemplate jdbc) {
        return new JdbcCustomerRepository(jdbc);
    }

    @Bean
    CustomerService customerService(CustomerRepository repository) {
        return new CustomerService(repository);
    }
}
