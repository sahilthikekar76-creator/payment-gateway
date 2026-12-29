package com.parkease.parkease_gateway_service.security.filter;

import com.parkease.parkease_gateway_service.security.authentication.MerchantPrincipal;
import com.parkease.parkease_gateway_service.security.service.MerchantApiKeyAuthenticationService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class MerchantApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final MerchantApiKeyAuthenticationService authenticationService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        System.out.println("========== API KEY FILTER EXECUTED ==========");
        String apiKey = request.getHeader("X-API-KEY");

        System.out.println(
                "API KEY HEADER: " +
                        (apiKey == null ? "MISSING" : "PRESENT")
        );

        if (apiKey == null || apiKey.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }


        MerchantPrincipal merchantPrincipal;

        try {
            merchantPrincipal = authenticationService.authenticate(apiKey);

        } catch (BadCredentialsException exception) {


            System.out.println("API KEY AUTHENTICATION FAILED");

            SecurityContextHolder.clearContext();

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid API key"
            );

            return;
        }
        System.out.println("Authenticated merchant: "
                + merchantPrincipal.getMerchantCode());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        merchantPrincipal,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_MERCHANT"))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
        System.out.println("Authorities: "
                + SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities());
        filterChain.doFilter(request, response);
    }
}
