package com.lab.review.service;

import com.lab.review.domain.Customer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class CustomerDirectoryService {

    public List<Customer> deduplicateByEmail(List<Customer> customers) {
        Set<String> seenEmails = new HashSet<>();
        List<Customer> unique = new ArrayList<>();

        for (Customer customer : customers) {
            if (seenEmails.add(customer.getEmail())) {
                unique.add(customer);
            }
        }

        return unique;
    }

    public void purgePlaceholderCustomers(List<Customer> customers) {
        for (Customer customer : customers) {
            if (isPlaceholder(customer)) {
                customers.remove(customer);
            }
        }
    }

    private boolean isPlaceholder(Customer customer) {
        return customer.getDisplayName() == null || customer.getDisplayName().isBlank();
    }
}
