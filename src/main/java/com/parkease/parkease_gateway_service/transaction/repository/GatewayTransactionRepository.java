package com.parkease.parkease_gateway_service.transaction.repository;

import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GatewayTransactionRepository
        extends JpaRepository<GatewayTransaction, Long> {

    Optional<GatewayTransaction> findByGatewayPaymentId(String gatewayPaymentId);

    List<GatewayTransaction> findByGatewayOrder_Id(Long gatewayOrderId);

    Optional<GatewayTransaction> findFirstByGatewayOrder_IdOrderByCreatedAtDesc(
            Long gatewayOrderId
    );

    boolean existsByGatewayOrder_IdAndStatusIn(
            Long gatewayOrderId,
            Collection<TransactionStatus> statuses
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT t FROM GatewayTransaction t
       WHERE t.gatewayPaymentId = :gatewayPaymentId
       """)
    Optional<GatewayTransaction> findByGatewayPaymentIdForUpdate(
            @Param("gatewayPaymentId") String gatewayPaymentId
    );

    Optional<GatewayTransaction> findByProviderTransactionId(String providerTransactionId);

    List<GatewayTransaction>findByStatusIn(Collection<TransactionStatus>statuses);

    @Query("""
            SELECT t FROM GatewayTransaction t
            WHERE t.status IN :statuses
            AND t.reconciliationAttempts< :maxAttempts
            AND(
                t.nextReconciliationAt IS NULL OR t.nextReconciliationAt<= :now   
            )
            """)
    List<GatewayTransaction>findEligibleForReconciliation(@Param("statuses")Collection<TransactionStatus>statuses,
                                                          @Param("maxAttempts")int maxAttempts,
                                                          @Param("now")LocalDateTime now);
}
