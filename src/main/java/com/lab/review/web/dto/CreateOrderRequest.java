package com.lab.review.web.dto;

import com.lab.review.domain.OrderStatus;
import java.math.BigDecimal;

public record CreateOrderRequest(
        Long customerId,
        String reference,
        BigDecimal totalAmount,
        String currency,
        OrderStatus status) {
}
