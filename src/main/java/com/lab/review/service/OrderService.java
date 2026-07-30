package com.lab.review.service;

import com.lab.review.domain.Customer;
import com.lab.review.domain.Order;
import com.lab.review.domain.OrderStatus;
import com.lab.review.repository.CustomerRepository;
import com.lab.review.repository.OrderRepository;
import com.lab.review.security.TenantContextHolder;
import com.lab.review.web.dto.CreateOrderRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<Order> listOrdersForTenant() {
        Long organizationId = TenantContextHolder.require().organizationId();
        return orderRepository.findByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public Order getOrderForTenant(Long orderId) {
        Long organizationId = TenantContextHolder.require().organizationId();
        return orderRepository.findByIdAndOrganizationId(orderId, organizationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional(readOnly = true)
    public Order searchByReference(String reference) {
        return orderRepository.findByReference(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Long organizationId = TenantContextHolder.require().organizationId();
        Customer customer = customerRepository.findByIdAndOrganizationId(request.customerId(), organizationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer not found"));

        OrderStatus status = request.status() == null ? OrderStatus.DRAFT : request.status();
        Order order = new Order(
                organizationId,
                customer.getId(),
                request.reference(),
                status,
                request.totalAmount(),
                request.currency());
        return orderRepository.save(order);
    }
}
