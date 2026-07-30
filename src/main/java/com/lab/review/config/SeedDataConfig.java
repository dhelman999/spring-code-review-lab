package com.lab.review.config;

import com.lab.review.domain.Customer;
import com.lab.review.domain.Order;
import com.lab.review.domain.OrderStatus;
import com.lab.review.domain.Organization;
import com.lab.review.domain.Subscription;
import com.lab.review.domain.SubscriptionStatus;
import com.lab.review.repository.CustomerRepository;
import com.lab.review.repository.OrderRepository;
import com.lab.review.repository.OrganizationRepository;
import com.lab.review.repository.SubscriptionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local")
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedDemoData(
            OrganizationRepository organizationRepository,
            CustomerRepository customerRepository,
            OrderRepository orderRepository,
            SubscriptionRepository subscriptionRepository) {
        return args -> {
            if (organizationRepository.count() > 0) {
                return;
            }

            Organization acme = organizationRepository.save(new Organization("acme", "Acme Billing"));
            Organization globex = organizationRepository.save(new Organization("globex", "Globex Corp"));

            Customer acmeCustomer = customerRepository.save(
                    new Customer(acme.getId(), "alice@acme.test", "Alice Acme"));
            Customer globexCustomer = customerRepository.save(
                    new Customer(globex.getId(), "bob@globex.test", "Bob Globex"));

            orderRepository.save(new Order(
                    acme.getId(),
                    acmeCustomer.getId(),
                    "ORD-ACME-001",
                    OrderStatus.PAID,
                    new BigDecimal("120.00"),
                    "USD"));
            orderRepository.save(new Order(
                    globex.getId(),
                    globexCustomer.getId(),
                    "ORD-GLOBEX-001",
                    OrderStatus.PENDING_PAYMENT,
                    new BigDecimal("89.50"),
                    "USD"));

            subscriptionRepository.save(new Subscription(
                    acme.getId(),
                    acmeCustomer.getId(),
                    SubscriptionStatus.ACTIVE,
                    "PRO",
                    new BigDecimal("49.00"),
                    Instant.now().plus(20, ChronoUnit.DAYS)));
        };
    }
}
