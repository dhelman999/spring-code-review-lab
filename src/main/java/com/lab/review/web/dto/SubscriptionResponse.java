package com.lab.review.web.dto;

import com.lab.review.domain.SubscriptionStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record SubscriptionResponse(
        Long id,
        Long customerId,
        SubscriptionStatus status,
        String planCode,
        BigDecimal monthlyAmount,
        Instant renewsAt) {
}
