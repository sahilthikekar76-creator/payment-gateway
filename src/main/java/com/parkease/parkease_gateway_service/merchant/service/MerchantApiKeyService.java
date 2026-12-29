package com.parkease.parkease_gateway_service.merchant.service;


import com.parkease.parkease_gateway_service.merchant.dto.MerchantApiKeyResponse;

import java.time.LocalDateTime;

public interface MerchantApiKeyService {

    MerchantApiKeyResponse generateApiKey(
            Long merchantId,
            LocalDateTime expiresAt
    );
    void revokeApiKey(Long apiKeyId, Long merchantId);
}

