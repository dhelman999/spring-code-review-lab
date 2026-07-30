package com.lab.review.repository;

import com.lab.review.domain.Subscription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByIdAndOrganizationId(Long id, Long organizationId);

    List<Subscription> findByOrganizationId(Long organizationId);
}
