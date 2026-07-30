package com.lab.review.service;

import com.lab.review.domain.OrderStatus;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    public BigDecimal calculateOrderTotal(BigDecimal subtotal, BigDecimal discountPercent, OrderStatus status) {
        BigDecimal normalized = normalizeCurrency(subtotal);
        return applyDiscountIfPresent(normalized, discountPercent);
    }

    private BigDecimal normalizeCurrency(BigDecimal amount) {
        return amount.setScale(2);
    }

    private BigDecimal applyDiscountIfPresent(BigDecimal subtotal, BigDecimal discountPercent) {
        if (discountPercent == null || discountPercent.signum() <= 0) {
            return subtotal;
        }
        BigDecimal multiplier = BigDecimal.ONE.subtract(discountPercent.movePointLeft(2));
        return subtotal.multiply(multiplier).setScale(2);
    }
}
