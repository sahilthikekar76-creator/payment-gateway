package com.parkease.parkease_gateway_service.merchant.webhook.service.impl;

import com.parkease.parkease_gateway_service.merchant.webhook.service.MerchantWebhookSignatureGenerator;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Component
public class MerchantWebhookSignatureGeneratorImpl
        implements MerchantWebhookSignatureGenerator {

    @Override
    public String generateSignature(String payload, String secret) {

        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);

            byte[] hash = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            return "sha256=" + HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to generate webhook signature", e
            );
        }
    }
}