package com.lab.review.repository;

import com.lab.review.domain.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByOrganizationId(Long organizationId);

    Optional<Customer> findByIdAndOrganizationId(Long id, Long organizationId);
}
