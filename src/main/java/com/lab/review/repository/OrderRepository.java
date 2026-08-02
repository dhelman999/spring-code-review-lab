package com.lab.review.repository;

import com.lab.review.domain.Order;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndOrganizationId(Long id, Long organizationId);

    List<Order> findByOrganizationId(Long organizationId);

    Optional<Order> findByReference(String reference);
}
