package com.parkease.parkease_gateway_service.merchant.webhook.service.impl;

import com.parkease.parkease_gateway_service.merchant.webhook.entity.MerchantWebhookConfig;
import com.parkease.parkease_gateway_service.merchant.webhook.entity.MerchantWebhookOutboxEvent;
import com.parkease.parkease_gateway_service.merchant.webhook.enums.WebhookDeliveryStatus;
import com.parkease.parkease_gateway_service.merchant.webhook.repository.MerchantWebhookConfigRepository;
import com.parkease.parkease_gateway_service.merchant.webhook.repository.MerchantWebhookOutboxRepository;
import com.parkease.parkease_gateway_service.merchant.webhook.service.MerchantWebhookDispatcher;
import com.parkease.parkease_gateway_service.merchant.webhook.service.MerchantWebhookSignatureGenerator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MerchantWebhookDispatcherImpl implements MerchantWebhookDispatcher {

    private static final int MAX_ATTEMPTS = 5;

    private final MerchantWebhookOutboxRepository outboxRepository;
    private final MerchantWebhookConfigRepository configRepository;
    private final MerchantWebhookSignatureGenerator signatureGenerator;
    private final RestClient.Builder restClientBuilder;

    @Override
    public void dispatchPendingEvents() {

        LocalDateTime now = LocalDateTime.now();

        List<MerchantWebhookOutboxEvent> events =
                outboxRepository
                        .findTop50ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
                                WebhookDeliveryStatus.PENDING,
                                now
                        );

        for (MerchantWebhookOutboxEvent event : events) {
            deliverEvent(event);
        }
    }

    private void deliverEvent(MerchantWebhookOutboxEvent event) {

        try {

            MerchantWebhookConfig config = configRepository
                    .findByMerchant_IdAndEnabledTrue(event.getMerchant().getId())
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Active webhook configuration not found for merchant"
                            )
                    );

            String payload = event.getPayload();

            String signature = signatureGenerator.generateSignature(
                    payload,
                    config.getWebhookSecret()
            );

            restClientBuilder.build()
                    .post()
                    .uri(config.getWebhookUrl())
                    .header("Content-Type", "application/json")
                    .header("X-Gateway-Event-Id", event.getEventId())
                    .header("X-Gateway-Signature", signature)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            event.setStatus(WebhookDeliveryStatus.DELIVERED);
            event.setDeliveredAt(LocalDateTime.now());
            event.setLastError(null);

            outboxRepository.save(event);

            log.info(
                    "Merchant webhook delivered successfully. Event ID: {}",
                    event.getEventId()
            );

        } catch (Exception e) {

            handleDeliveryFailure(event, e);

        }
    }

    private void handleDeliveryFailure(
            MerchantWebhookOutboxEvent event,
            Exception exception
    ) {

        int attempts = event.getAttempts() + 1;

        event.setAttempts(attempts);

        String error = exception.getMessage();

        if (error == null || error.isBlank()) {
            error = exception.getClass().getSimpleName();
        }

        event.setLastError(
                error.length() > 1000
                        ? error.substring(0, 1000)
                        : error
        );

        if (attempts >= MAX_ATTEMPTS) {

            event.setStatus(WebhookDeliveryStatus.FAILED);

            log.error(
                    "Merchant webhook delivery permanently failed. Event ID: {}",
                    event.getEventId()
            );

        } else {

            event.setNextAttemptAt(
                    LocalDateTime.now().plusSeconds(
                            30L * (1L << (attempts - 1))
                    )
            );

            log.warn(
                    "Merchant webhook delivery failed. Event ID: {}. Retry attempt: {}",
                    event.getEventId(),
                    attempts
            );
        }

        outboxRepository.save(event);
    }
}