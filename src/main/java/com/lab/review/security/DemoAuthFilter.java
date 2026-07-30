package com.lab.review.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter;
import org.springframework.stereotype.Component;

@Component
public class DemoAuthFilter extends AbstractPreAuthenticatedProcessingFilter {

    @Override
    protected Object getPreAuthenticatedPrincipal(HttpServletRequest request) {
        String orgHeader = request.getHeader("X-Organization-Id");
        String userHeader = request.getHeader("X-User");
        if (orgHeader == null || userHeader == null) {
            return null;
        }
        return userHeader;
    }

    @Override
    protected Object getPreAuthenticatedCredentials(HttpServletRequest request) {
        return "N/A";
    }

    @Override
    protected void successfulAuthentication(
            HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            org.springframework.security.core.Authentication authResult) {
        String orgHeader = request.getHeader("X-Organization-Id");
        Long organizationId = Long.parseLong(orgHeader);
        TenantContext tenantContext = new TenantContext(organizationId, authResult.getName());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                authResult.getPrincipal(),
                authResult.getCredentials(),
                java.util.List.of(new SimpleGrantedAuthority("ROLE_USER")));
        authentication.setDetails(tenantContext);
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
