package com.lab.review.web;

import com.lab.review.domain.Subscription;
import com.lab.review.web.dto.SubscriptionResponse;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionMapper {

    public SubscriptionResponse toResponse(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getCustomerId(),
                subscription.getStatus(),
                subscription.getPlanCode(),
                subscription.getMonthlyAmount(),
                subscription.getRenewsAt());
    }
}
