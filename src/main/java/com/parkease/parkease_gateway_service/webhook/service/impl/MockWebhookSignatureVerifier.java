package com.parkease.parkease_gateway_service.webhook.service.impl;

import com.parkease.parkease_gateway_service.webhook.service.WebhookSignatureVerifier;
import org.springframework.stereotype.Component;

@Component
public class MockWebhookSignatureVerifier implements WebhookSignatureVerifier {

    @Override
    public boolean verify(String payload, String signature) {
        return "mock-valid-signature".equals(signature);
    }
}