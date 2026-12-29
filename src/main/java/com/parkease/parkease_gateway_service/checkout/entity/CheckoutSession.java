
package com.parkease.parkease_gateway_service.checkout.entity;

import com.parkease.parkease_gateway_service.checkout.enums.CheckoutSessionStatus;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;

import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "checkout_sessions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_checkout_token_hash",
                        columnNames = "token_hash"
                ),
                @UniqueConstraint(
                        name = "uk_checkout_transaction",
                        columnNames = "gateway_transaction_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "gateway_transaction_id",
            nullable = false
    )
    private GatewayTransaction gatewayTransaction;

    @Column(
            name = "token_hash",
            nullable = false,
            unique = true,
            length = 64
    )
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CheckoutSessionStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;

        if (status == null) {
            status = CheckoutSessionStatus.ACTIVE;
        }

        if (expiresAt == null) {
            expiresAt = now.plusMinutes(15);
        }
    }
}

