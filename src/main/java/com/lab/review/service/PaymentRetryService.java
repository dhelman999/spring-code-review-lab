package com.lab.review.service;

import com.lab.review.domain.Order;
import com.lab.review.domain.OrderStatus;
import com.lab.review.repository.OrderRepository;
import com.lab.review.security.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentRetryService {

    private static final Logger log = LoggerFactory.getLogger(PaymentRetryService.class);

    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;

    public PaymentRetryService(OrderRepository orderRepository, PaymentGateway paymentGateway) {
        this.orderRepository = orderRepository;
        this.paymentGateway = paymentGateway;
    }

    public RetryPaymentResult retryPayment(Long orderId) {
        Long organizationId = TenantContextHolder.require().organizationId();
        Order order = orderRepository.findByIdAndOrganizationId(orderId, organizationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        try {
            paymentGateway.charge(order.getReference(), order.getTotalAmount(), order.getCurrency());
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);
            return RetryPaymentResult.success(order.getReference());
        } catch (Exception ex) {
            log.warn("Payment retry failed for order {}: {}", orderId, ex.getMessage());
            return RetryPaymentResult.failed();
        }
    }

    public record RetryPaymentResult(boolean success, String reference) {
        public static RetryPaymentResult success(String reference) {
            return new RetryPaymentResult(true, reference);
        }

        public static RetryPaymentResult failed() {
            return new RetryPaymentResult(false, null);
        }
    }
}
