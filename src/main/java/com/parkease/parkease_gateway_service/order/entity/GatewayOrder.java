package com.parkease.parkease_gateway_service.order.entity;

import com.parkease.parkease_gateway_service.merchant.entity.Merchant;
import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "gateway_orders",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_gateway_order_id",
                        columnNames = "gateway_order_id"
                ),
                @UniqueConstraint(
                        name = "uk_merchant_idempotency",
                        columnNames = {"merchant_id", "idempotency_key"}
                ),
                @UniqueConstraint(
                        name = "uk_merchant_order",
                        columnNames = {"merchant_id", "merchant_order_id"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GatewayOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gateway_order_id", nullable = false, unique = true, length = 50)
    private String gatewayOrderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "merchant_order_id", nullable = false, length = 100)
    private String merchantOrderId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "checkout_url", length = 500)
    private String checkoutUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LocalDateTime expiresAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = OrderStatus.CREATED;
        }

        if (currency == null) {
            currency = "INR";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}