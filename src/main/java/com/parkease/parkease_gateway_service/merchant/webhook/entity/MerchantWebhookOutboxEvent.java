package com.parkease.parkease_gateway_service.merchant.webhook.entity;

import com.parkease.parkease_gateway_service.merchant.entity.Merchant;
import com.parkease.parkease_gateway_service.merchant.webhook.enums.WebhookDeliveryStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "merchant_webhook_outbox",
        indexes = {
                @Index(
                        name = "idx_webhook_outbox_status_next_attempt",
                        columnList = "status, next_attempt_at"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_webhook_outbox_event_id",
                        columnNames = "event_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantWebhookOutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 100)
    private String eventId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WebhookDeliveryStatus status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at")
    private LocalDateTime nextAttemptAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime deliveredAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        if (status == null) {
            status = WebhookDeliveryStatus.PENDING;
        }

        if (attempts < 0) {
            attempts = 0;
        }
    }
}
