package com.parkease.parkease_gateway_service.merchant.dto;

import com.parkease.parkease_gateway_service.merchant.enums.ApiKeyStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MerchantApiKeyResponse {

    private Long id;
    private String apiKey;
    private String keyPrefix;
    private ApiKeyStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}

