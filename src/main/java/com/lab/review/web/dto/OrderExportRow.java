package com.lab.review.web.dto;

public record OrderExportRow(
        String reference,
        String customerEmail,
        String status,
        String totalAmount,
        String currency) {
}
