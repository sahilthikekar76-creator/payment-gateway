package com.parkease.parkease_gateway_service.merchant.webhook.service.impl;

import com.parkease.parkease_gateway_service.merchant.webhook.entity.MerchantWebhookOutboxEvent;
import com.parkease.parkease_gateway_service.merchant.webhook.enums.MerchantWebhookEventType;
import com.parkease.parkease_gateway_service.merchant.webhook.enums.WebhookDeliveryStatus;
import com.parkease.parkease_gateway_service.merchant.webhook.repository.MerchantWebhookOutboxRepository;
import com.parkease.parkease_gateway_service.merchant.webhook.service.MerchantWebhookOutboxService;
import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantWebhookOutboxServiceImpl
        implements MerchantWebhookOutboxService {

    private final MerchantWebhookOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void createPaymentEvent(
            GatewayOrder order,
            GatewayTransaction transaction
    ) {

        MerchantWebhookEventType eventType = switch (transaction.getStatus()) {
            case CAPTURED -> MerchantWebhookEventType.PAYMENT_CAPTURED;
            case FAILED -> MerchantWebhookEventType.PAYMENT_FAILED;
            case CANCELLED -> MerchantWebhookEventType.PAYMENT_CANCELLED;
            default -> throw new IllegalArgumentException(
                    "Unsupported webhook transaction status: " + transaction.getStatus()
            );
        };

        String eventId = "evt_" + UUID.randomUUID();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventId", eventId);
        payload.put("eventType", eventType.name());
        payload.put("gatewayOrderId", order.getGatewayOrderId());
        payload.put("gatewayPaymentId", transaction.getGatewayPaymentId());
        payload.put("merchantOrderId", order.getMerchantOrderId());
        payload.put("amount", transaction.getAmount());
        payload.put("currency", order.getCurrency());
        payload.put("transactionStatus", transaction.getStatus().name());
        payload.put("occurredAt", LocalDateTime.now());

        try {
            String jsonPayload = objectMapper.writeValueAsString(payload);

            MerchantWebhookOutboxEvent event = MerchantWebhookOutboxEvent.builder()
                    .eventId(eventId)
                    .merchant(order.getMerchant())
                    .eventType(eventType.name())
                    .payload(jsonPayload)
                    .status(WebhookDeliveryStatus.PENDING)
                    .attempts(0)
                    .nextAttemptAt(LocalDateTime.now())
                    .build();

            outboxRepository.save(event);

        } catch (JacksonException exception) {
            throw new IllegalStateException(
                    "Failed to serialize merchant webhook payload",
                    exception
            );
        }
    }
}