package com.lab.review.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lab.review.domain.Customer;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CustomerDirectoryServiceTest {

    private final CustomerDirectoryService customerDirectoryService = new CustomerDirectoryService();

    @Test
    void deduplicatesExactEmailMatches() {
        List<Customer> customers = List.of(
                new Customer(1L, "jane@acme.com", "Jane"),
                new Customer(1L, "jane@acme.com", "Jane Duplicate"),
                new Customer(1L, "bob@acme.com", "Bob"));

        List<Customer> unique = customerDirectoryService.deduplicateByEmail(customers);

        assertEquals(2, unique.size());
    }

    @Test
    void purgesLeadingPlaceholderCustomer() {
        List<Customer> customers = new ArrayList<>(List.of(
                new Customer(1L, "placeholder@acme.com", " "),
                new Customer(1L, "bob@acme.com", "Bob")));

        customerDirectoryService.purgePlaceholderCustomers(customers);

        assertEquals(1, customers.size());
    }
}
