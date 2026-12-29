package com.parkease.parkease_gateway_service.reconciliation.entity;


import com.parkease.parkease_gateway_service.reconciliation.enums.ReconciliationStatus;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name="reconciliation_records"
)
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReconciliationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="transaction_id",nullable = false)
    private GatewayTransaction gatewayTransaction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus previousGatewayStatus;

    @Enumerated(EnumType.STRING)
    private TransactionStatus providerReportedStatus;

    @Enumerated(EnumType.STRING)
    private TransactionStatus finalGatewayStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReconciliationStatus reconciliationStatus;

    @Column(length = 500)
    private String message;

    @Column(nullable = false)
    private LocalDateTime checkedAt;
}
