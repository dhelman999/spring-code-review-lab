package com.lab.review.service;

import org.junit.jupiter.api.Test;

import com.lab.review.domain.OrderStatus;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    void appliesMinimumCharge() {
        BigDecimal total = pricingService.calculateOrderTotal(
                new BigDecimal("2.00"), BigDecimal.ZERO, OrderStatus.DRAFT);
        assertEquals(new BigDecimal("5.00"), total);
    }

    @Test
    void rejectsCancelledOrders() {
        assertThrows(IllegalStateException.class, () ->
                pricingService.calculateOrderTotal(
                        new BigDecimal("100.00"), BigDecimal.ZERO, OrderStatus.CANCELLED));
    }
}
