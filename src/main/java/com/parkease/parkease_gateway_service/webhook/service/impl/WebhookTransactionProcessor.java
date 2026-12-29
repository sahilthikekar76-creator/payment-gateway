
package com.parkease.parkease_gateway_service.webhook.service.impl;

import com.parkease.parkease_gateway_service.exception.InvalidWebhookSignatureException;
import com.parkease.parkease_gateway_service.exception.InvalidWebhookPayloadException;
import com.parkease.parkease_gateway_service.exception.InvalidWebhookDataException;
import com.parkease.parkease_gateway_service.exception.WebhookPaymentNotFoundException;

import com.parkease.parkease_gateway_service.provider.enums.PaymentProvider;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.repository.GatewayTransactionRepository;
import com.parkease.parkease_gateway_service.transaction.service.PaymentStateService;

import com.parkease.parkease_gateway_service.webhook.dto.ProviderWebhookRequest;
import com.parkease.parkease_gateway_service.webhook.entity.WebhookEvent;
import com.parkease.parkease_gateway_service.webhook.enums.WebhookEventStatus;
import com.parkease.parkease_gateway_service.webhook.repository.WebhookEventRepository;
import com.parkease.parkease_gateway_service.webhook.service.WebhookSignatureVerifier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WebhookTransactionProcessor {

    private final WebhookSignatureVerifier signatureVerifier;
    private final ObjectMapper objectMapper;
    private final WebhookEventRepository webhookEventRepository;
    private final GatewayTransactionRepository transactionRepository;
    private final PaymentStateService paymentStateService;

    @Transactional
    public void processWebhookTransaction(
            String provider,
            String payload,
            String signature
    ) {

        // 1. Identify provider
        PaymentProvider paymentProvider;

        try {
            paymentProvider = PaymentProvider.valueOf(
                    provider.toUpperCase()
            );
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new InvalidWebhookPayloadException(
                    "Unsupported payment provider"
            );
        }

        if (paymentProvider != PaymentProvider.MOCK) {
            throw new InvalidWebhookPayloadException(
                    "Unsupported payment provider"
            );
        }

        // 2. Verify signature
        if (!signatureVerifier.verify(payload, signature)) {
            throw new InvalidWebhookSignatureException(
                    "Invalid webhook signature"
            );
        }

        // 3. Convert JSON into DTO
        ProviderWebhookRequest webhookRequest;

        try {
            webhookRequest = objectMapper.readValue(
                    payload,
                    ProviderWebhookRequest.class
            );
        } catch (JacksonException exception) {
            throw new InvalidWebhookPayloadException(
                    "Invalid webhook payload"
            );
        }

        if (webhookRequest == null) {
            throw new InvalidWebhookPayloadException(
                    "Webhook payload cannot be empty"
            );
        }

        // 4. Validate required fields
        if (webhookRequest.getEventId() == null
                || webhookRequest.getEventId().isBlank()
                || webhookRequest.getEventType() == null
                || webhookRequest.getEventType().isBlank()
                || webhookRequest.getPaymentStatus() == null
                || webhookRequest.getAmount() == null
                || webhookRequest.getCurrency() == null
                || webhookRequest.getCurrency().isBlank()) {

            throw new InvalidWebhookPayloadException(
                    "Missing required webhook fields"
            );
        }

        // 5. Check duplicate event
        boolean alreadyReceived = webhookEventRepository
                .findByProviderAndEventId(
                        paymentProvider,
                        webhookRequest.getEventId()
                )
                .isPresent();

        if (alreadyReceived) {
            return;
        }

        // 6. Identify payment transaction
        GatewayTransaction transaction;

        if (webhookRequest.getGatewayPaymentId() != null
                && !webhookRequest.getGatewayPaymentId().isBlank()) {

            transaction = transactionRepository
                    .findByGatewayPaymentId(
                            webhookRequest.getGatewayPaymentId()
                    )
                    .orElseThrow(() ->
                            new WebhookPaymentNotFoundException(
                                    "Payment transaction not found"
                            )
                    );

        } else if (webhookRequest.getProviderTransactionId() != null
                && !webhookRequest.getProviderTransactionId().isBlank()) {

            transaction = transactionRepository
                    .findByProviderTransactionId(
                            webhookRequest.getProviderTransactionId()
                    )
                    .orElseThrow(() ->
                            new WebhookPaymentNotFoundException(
                                    "Payment transaction not found"
                            )
                    );

        } else {
            throw new InvalidWebhookPayloadException(
                    "Payment identifier is missing"
            );
        }

        // 7. Verify provider
        if (transaction.getProvider() != paymentProvider) {
            throw new InvalidWebhookDataException(
                    "Payment provider mismatch"
            );
        }

        // 8. Verify provider transaction ID
        if (webhookRequest.getProviderTransactionId() != null
                && !webhookRequest.getProviderTransactionId()
                .equals(transaction.getProviderTransactionId())) {

            throw new InvalidWebhookDataException(
                    "Provider transaction ID mismatch"
            );
        }

        // 9. Verify amount
        if (webhookRequest.getAmount()
                .compareTo(transaction.getAmount()) != 0) {

            throw new InvalidWebhookDataException(
                    "Payment amount mismatch"
            );
        }

        // 10. Verify currency
        if (!webhookRequest.getCurrency()
                .equalsIgnoreCase(transaction.getCurrency())) {

            throw new InvalidWebhookDataException(
                    "Payment currency mismatch"
            );
        }

        // 11. Save webhook event
        WebhookEvent webhookEvent = WebhookEvent.builder()
                .eventId(webhookRequest.getEventId())
                .provider(paymentProvider)
                .eventType(webhookRequest.getEventType())
                .gatewayPaymentId(transaction.getGatewayPaymentId())
                .providerTransactionId(
                        webhookRequest.getProviderTransactionId()
                )
                .status(WebhookEventStatus.RECEIVED)
                .build();

        webhookEventRepository.saveAndFlush(webhookEvent);

        // 12. Update payment state
        paymentStateService.applyPaymentResult(
                transaction.getGatewayPaymentId(),
                webhookRequest.getPaymentStatus()
        );

        // 13. Mark event as processed
        webhookEvent.setStatus(WebhookEventStatus.PROCESSED);
        webhookEvent.setProcessedAt(LocalDateTime.now());
    }

    // Called after the previous transaction has rolled back.
    @Transactional(readOnly = true)
    public boolean eventExists(
            String provider,
            String payload,
            String signature
    ) {

        PaymentProvider paymentProvider;

        try {
            paymentProvider = PaymentProvider.valueOf(
                    provider.toUpperCase()
            );
        } catch (IllegalArgumentException | NullPointerException exception) {
            return false;
        }

        if (paymentProvider != PaymentProvider.MOCK
                || !signatureVerifier.verify(payload, signature)) {
            return false;
        }

        ProviderWebhookRequest request;

        try {
            request = objectMapper.readValue(
                    payload,
                    ProviderWebhookRequest.class
            );
        } catch (JacksonException exception) {
            return false;
        }

        if (request == null
                || request.getEventId() == null
                || request.getEventId().isBlank()) {
            return false;
        }

        return webhookEventRepository
                .findByProviderAndEventId(
                        paymentProvider,
                        request.getEventId()
                )
                .isPresent();
    }
}
