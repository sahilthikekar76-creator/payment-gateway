package com.parkease.parkease_gateway_service.merchant.webhook.service;

public interface MerchantWebhookSignatureGenerator {

    String generateSignature(String payload, String secret);

}
