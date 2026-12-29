package com.parkease.parkease_gateway_service.webhook.service;

public interface WebhookService {
    void processWebhook(
            String provider,
            String payload,
            String signature
    );
}
