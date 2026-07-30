package com.lab.review.security;

public record TenantContext(Long organizationId, String principalName) {
}
