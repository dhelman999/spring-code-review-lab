package com.lab.review.web;

import com.lab.review.service.PaymentRetryService;
import com.lab.review.service.PaymentRetryService.RetryPaymentResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class PaymentRetryController {

    private final PaymentRetryService paymentRetryService;

    public PaymentRetryController(PaymentRetryService paymentRetryService) {
        this.paymentRetryService = paymentRetryService;
    }

    @PostMapping("/{orderId}/retry-payment")
    public RetryPaymentResult retryPayment(@PathVariable Long orderId) {
        return paymentRetryService.retryPayment(orderId);
    }
}
