package com.parkease.parkease_gateway_service.merchant.controller;

import com.parkease.parkease_gateway_service.merchant.dto.MerchantApiKeyResponse;
import com.parkease.parkease_gateway_service.merchant.service.MerchantApiKeyService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantApiKeyController {

    private final MerchantApiKeyService merchantApiKeyService;

    @PostMapping("/{merchantId}/api-keys")
    @ResponseStatus(HttpStatus.CREATED)
    public MerchantApiKeyResponse generateApiKey(
            @PathVariable Long merchantId,
            @RequestParam(required = false) LocalDateTime expiresAt
    ) {
        return merchantApiKeyService.generateApiKey(
                merchantId,
                expiresAt
        );
    }

    @DeleteMapping("/{merchantId}/api-keys/{apiKeyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeApiKey(
            @PathVariable Long merchantId,
            @PathVariable Long apiKeyId
    ) {
        merchantApiKeyService.revokeApiKey(
                apiKeyId,
                merchantId
        );
    }
}
