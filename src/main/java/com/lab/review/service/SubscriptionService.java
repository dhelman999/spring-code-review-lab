package com.lab.review.service;

import com.lab.review.domain.Subscription;
import com.lab.review.domain.SubscriptionStatus;
import com.lab.review.repository.SubscriptionRepository;
import com.lab.review.security.TenantContextHolder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional(readOnly = true)
    public List<Subscription> listSubscriptionsForTenant() {
        Long organizationId = TenantContextHolder.require().organizationId();
        return subscriptionRepository.findByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public Subscription getSubscriptionForTenant(Long subscriptionId) {
        Long organizationId = TenantContextHolder.require().organizationId();
        return subscriptionRepository.findByIdAndOrganizationId(subscriptionId, organizationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found"));
    }

    public Subscription renewSubscription(Long subscriptionId) {
        Subscription subscription = getSubscriptionForTenant(subscriptionId);
        subscription.setRenewsAt(Instant.now().plus(30, ChronoUnit.DAYS));
        return persistRenewal(subscription);
    }

    @Transactional
    private Subscription persistRenewal(Subscription subscription) {
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        return subscriptionRepository.save(subscription);
    }
}
