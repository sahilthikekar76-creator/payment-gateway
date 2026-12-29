package com.parkease.parkease_gateway_service.reconciliation.repository;

import com.parkease.parkease_gateway_service.reconciliation.entity.ReconciliationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReconciliationRecordRepository
        extends JpaRepository<ReconciliationRecord, Long> {

    List<ReconciliationRecord>
    findByGatewayTransaction_GatewayPaymentIdOrderByCheckedAtDesc(
            String gatewayPaymentId
    );

    Optional<ReconciliationRecord>
    findFirstByGatewayTransaction_GatewayPaymentIdOrderByCheckedAtDesc(
            String gatewayPaymentId
    );
}