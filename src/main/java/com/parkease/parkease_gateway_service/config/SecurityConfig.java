package com.parkease.parkease_gateway_service.config;


import com.parkease.parkease_gateway_service.security.filter.MerchantApiKeyAuthenticationFilter;
import com.parkease.parkease_gateway_service.security.service.MerchantApiKeyAuthenticationService;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final MerchantApiKeyAuthenticationService authenticationService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        MerchantApiKeyAuthenticationFilter apiKeyFilter =
                new MerchantApiKeyAuthenticationFilter(authenticationService);

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/checkout/**").permitAll()

                        .requestMatchers("/api/merchants/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/merchants/*/api-keys").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/webhooks/**").permitAll()
                        .requestMatchers("/api/**").hasRole("MERCHANT")
                        .anyRequest().denyAll()
                )

                .addFilterBefore(
                        apiKeyFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
