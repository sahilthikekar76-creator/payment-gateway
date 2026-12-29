package com.parkease.parkease_gateway_service.webhook.service;

public interface WebhookSignatureVerifier {
    boolean verify(
            String payload,
            String signature
    );
}
