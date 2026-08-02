package com.lab.review.service;

import com.lab.review.domain.Customer;
import com.lab.review.domain.Order;
import com.lab.review.repository.CustomerRepository;
import com.lab.review.repository.OrderRepository;
import com.lab.review.security.TenantContextHolder;
import com.lab.review.web.dto.OrderExportRow;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OrderExportService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public OrderExportService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    public String exportCsv() {
        Long organizationId = TenantContextHolder.require().organizationId();
        List<Order> orders = orderRepository.findByOrganizationId(organizationId);
        List<OrderExportRow> rows = buildExportRows(orders);
        return toCsv(rows);
    }

    private List<OrderExportRow> buildExportRows(List<Order> orders) {
        List<OrderExportRow> rows = new ArrayList<>();
        for (Order order : orders) {
            Customer customer = customerRepository.findById(order.getCustomerId()).orElseThrow();
            rows.add(new OrderExportRow(
                    order.getReference(),
                    customer.getEmail(),
                    order.getStatus().name(),
                    order.getTotalAmount().toPlainString(),
                    order.getCurrency()));
        }
        return rows;
    }

    private String toCsv(List<OrderExportRow> rows) {
        StringBuilder builder = new StringBuilder("reference,customerEmail,status,totalAmount,currency\n");
        for (OrderExportRow row : rows) {
            builder.append(row.reference()).append(',')
                    .append(row.customerEmail()).append(',')
                    .append(row.status()).append(',')
                    .append(row.totalAmount()).append(',')
                    .append(row.currency()).append('\n');
        }
        return builder.toString();
    }
}
