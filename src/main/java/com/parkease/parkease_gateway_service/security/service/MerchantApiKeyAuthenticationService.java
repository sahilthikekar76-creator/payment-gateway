
package com.parkease.parkease_gateway_service.security.service;

import com.parkease.parkease_gateway_service.common.util.ApiKeyHasher;
import com.parkease.parkease_gateway_service.merchant.entity.MerchantApiKey;
import com.parkease.parkease_gateway_service.merchant.enums.ApiKeyStatus;
import com.parkease.parkease_gateway_service.merchant.enums.MerchantStatus;
import com.parkease.parkease_gateway_service.merchant.repository.MerchantApiKeyRepository;
import com.parkease.parkease_gateway_service.security.authentication.MerchantPrincipal;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class MerchantApiKeyAuthenticationService {

    private final MerchantApiKeyRepository apiKeyRepository;
    private final ApiKeyHasher apiKeyHasher;

    @Transactional(readOnly = true)
    public MerchantPrincipal authenticate(String rawApiKey) {

        if (rawApiKey == null || rawApiKey.isBlank()) {
            throw new BadCredentialsException("Invalid API key");
        }

        String keyHash =apiKeyHasher.hashApiKey(rawApiKey);

        MerchantApiKey apiKey = apiKeyRepository.findByKeyHash(keyHash)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid API key"));

        if (apiKey.getStatus() != ApiKeyStatus.ACTIVE) {
            throw new BadCredentialsException("Invalid API key");
        }

        if (apiKey.getExpiresAt() != null &&
                !apiKey.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BadCredentialsException("Invalid API key");
        }

        var merchant = apiKey.getMerchant();

        if (merchant.getStatus() != MerchantStatus.ACTIVE) {
            throw new BadCredentialsException("Invalid API key");
        }

        return new MerchantPrincipal(
                merchant.getId(),
                merchant.getMerchantCode(),
                merchant.getBusinessName()
        );
    }
}
