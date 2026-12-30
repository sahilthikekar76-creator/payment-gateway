package com.parkease.parkease_gateway_service.merchant.webhook.repository;

import com.parkease.parkease_gateway_service.merchant.webhook.entity.MerchantWebhookOutboxEvent;
import com.parkease.parkease_gateway_service.merchant.webhook.enums.WebhookDeliveryStatus;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MerchantWebhookOutboxRepository
        extends JpaRepository<MerchantWebhookOutboxEvent, Long> {

    @EntityGraph(attributePaths = "merchant")
    List<MerchantWebhookOutboxEvent>
    findTop50ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
            WebhookDeliveryStatus status,
            LocalDateTime now
    );
}