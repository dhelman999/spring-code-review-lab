package com.lab.review.web;

import com.lab.review.domain.Order;
import com.lab.review.service.OrderService;
import com.lab.review.web.dto.CreateOrderRequest;
import com.lab.review.web.dto.OrderResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @GetMapping
    public List<OrderResponse> listOrders() {
        return orderService.listOrdersForTenant().stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @GetMapping("/search")
    public OrderResponse searchByReference(@RequestParam String reference) {
        Order order = orderService.searchByReference(reference);
        return orderMapper.toResponse(order);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable Long orderId) {
        Order order = orderService.getOrderForTenant(orderId);
        return orderMapper.toResponse(order);
    }

    @PostMapping
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrder(request);
        return orderMapper.toResponse(order);
    }
}
