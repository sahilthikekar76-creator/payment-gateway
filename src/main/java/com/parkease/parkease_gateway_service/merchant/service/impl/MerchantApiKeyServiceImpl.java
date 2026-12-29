package com.parkease.parkease_gateway_service.merchant.service.impl;


import com.parkease.parkease_gateway_service.common.util.ApiKeyHasher;
import com.parkease.parkease_gateway_service.merchant.dto.MerchantApiKeyResponse;
import com.parkease.parkease_gateway_service.merchant.entity.Merchant;
import com.parkease.parkease_gateway_service.merchant.entity.MerchantApiKey;
import com.parkease.parkease_gateway_service.merchant.enums.ApiKeyStatus;
import com.parkease.parkease_gateway_service.merchant.enums.MerchantStatus;
import com.parkease.parkease_gateway_service.merchant.repository.MerchantApiKeyRepository;
import com.parkease.parkease_gateway_service.merchant.repository.MerchantRepository;
import com.parkease.parkease_gateway_service.merchant.service.MerchantApiKeyService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MerchantApiKeyServiceImpl implements MerchantApiKeyService {

    private final MerchantApiKeyRepository apiKeyRepository;
    private final MerchantRepository merchantRepository;
    private final ApiKeyHasher apiKeyHasher;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public MerchantApiKeyResponse generateApiKey(
            Long merchantId,
            LocalDateTime expiresAt
    ) {

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Merchant not found"));

        if (merchant.getStatus() != MerchantStatus.ACTIVE) {
            throw new IllegalStateException("Inactive merchant cannot generate API keys");
        }

        if (expiresAt != null && !expiresAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Expiry must be in the future");
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String apiKey = "pg_live_" +
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(randomBytes);

        String keyPrefix = apiKey.substring(0, 15);

        String keyHash = apiKeyHasher.hashApiKey(apiKey);

        if (apiKeyRepository.existsByKeyHash(keyHash)) {
            throw new IllegalStateException("Generated API key collision");
        }

        MerchantApiKey merchantApiKey = MerchantApiKey.builder()
                .merchant(merchant)
                .keyHash(keyHash)
                .keyPrefix(keyPrefix)
                .status(ApiKeyStatus.ACTIVE)
                .expiresAt(expiresAt)
                .build();

        MerchantApiKey savedKey = apiKeyRepository.save(merchantApiKey);

        return MerchantApiKeyResponse.builder()
                .id(savedKey.getId())
                .apiKey(apiKey)
                .keyPrefix(savedKey.getKeyPrefix())
                .status(savedKey.getStatus())
                .createdAt(savedKey.getCreatedAt())
                .expiresAt(savedKey.getExpiresAt())
                .build();
    }


    @Override
    @Transactional
    public void revokeApiKey(Long apiKeyId, Long merchantId) {

        MerchantApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("API key not found"));

        if (!apiKey.getMerchant().getId().equals(merchantId)) {
            throw new IllegalArgumentException(
                    "API key does not belong to this merchant"
            );
        }

        if (apiKey.getStatus() == ApiKeyStatus.REVOKED) {
            throw new IllegalStateException("API key is already revoked");
        }

        apiKey.setStatus(ApiKeyStatus.REVOKED);
    }
}

