package com.lab.review.service;

import com.lab.review.domain.OrderStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    void appliesDiscount() {
        BigDecimal total = pricingService.calculateOrderTotal(
                new BigDecimal("100.00"), new BigDecimal("10"), OrderStatus.DRAFT);
        assertEquals(new BigDecimal("90.00"), total);
    }

    @Test
    void returnsSubtotalWhenNoDiscount() {
        BigDecimal total = pricingService.calculateOrderTotal(
                new BigDecimal("42.50"), null, OrderStatus.PAID);
        assertEquals(new BigDecimal("42.50"), total);
    }
}
