package com.lab.review.service;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PaymentGateway {

    public void charge(String reference, BigDecimal amount, String currency) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Invalid charge amount");
        }
        // Simulated gateway — always succeeds in happy-path demos
    }
}
