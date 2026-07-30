package com.lab.review.web;

import com.lab.review.domain.Subscription;
import com.lab.review.service.SubscriptionService;
import com.lab.review.web.dto.SubscriptionResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionMapper subscriptionMapper;

    public SubscriptionController(
            SubscriptionService subscriptionService,
            SubscriptionMapper subscriptionMapper) {
        this.subscriptionService = subscriptionService;
        this.subscriptionMapper = subscriptionMapper;
    }

    @GetMapping
    public List<SubscriptionResponse> listSubscriptions() {
        return subscriptionService.listSubscriptionsForTenant().stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    @GetMapping("/{subscriptionId}")
    public SubscriptionResponse getSubscription(@PathVariable Long subscriptionId) {
        Subscription subscription = subscriptionService.getSubscriptionForTenant(subscriptionId);
        return subscriptionMapper.toResponse(subscription);
    }

    @PostMapping("/{subscriptionId}/renew")
    public SubscriptionResponse renewSubscription(@PathVariable Long subscriptionId) {
        Subscription subscription = subscriptionService.renewSubscription(subscriptionId);
        return subscriptionMapper.toResponse(subscription);
    }
}
