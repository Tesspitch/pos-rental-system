package com.tesspitch.pos_rental_system.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;
import java.util.Collection;

public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        boolean isAdmin = authorities.stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean isCustomer = authorities.stream().anyMatch(a -> "ROLE_CUSTOMER".equals(a.getAuthority()));

        if (isAdmin) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }

        if (isCustomer) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }

        // fallback
        response.sendRedirect(request.getContextPath() + "/");
    }
}
