package com.lab.review.service;

import com.lab.review.domain.OrderStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    private static final BigDecimal MINIMUM_CHARGE = new BigDecimal("5.00");

    public BigDecimal calculateOrderTotal(BigDecimal subtotal, BigDecimal discountPercent, OrderStatus status) {
        if (status == OrderStatus.CANCELLED || status == OrderStatus.REFUNDED) {
            throw new IllegalStateException("Cannot price order in status " + status);
        }

        BigDecimal discounted = applyDiscount(subtotal, discountPercent);
        BigDecimal withMinimum = discounted.max(MINIMUM_CHARGE);
        return withMinimum.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal applyDiscount(BigDecimal subtotal, BigDecimal discountPercent) {
        if (discountPercent == null || discountPercent.signum() <= 0) {
            return subtotal;
        }
        BigDecimal cappedDiscount = discountPercent.min(new BigDecimal("50"));
        BigDecimal multiplier = BigDecimal.ONE.subtract(
                cappedDiscount.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        return subtotal.multiply(multiplier);
    }
}
