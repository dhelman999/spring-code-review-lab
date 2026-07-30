package com.lab.review.web.dto;

import com.lab.review.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
        Long id,
        String reference,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt) {
}
