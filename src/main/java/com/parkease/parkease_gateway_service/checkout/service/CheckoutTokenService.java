
package com.parkease.parkease_gateway_service.checkout.service;

import com.parkease.parkease_gateway_service.common.util.ApiKeyHasher;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class CheckoutTokenService {

    private final ApiKeyHasher apiKeyHasher;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    public String hashToken(String token) {

        return apiKeyHasher.hashApiKey(token);

    }
}
