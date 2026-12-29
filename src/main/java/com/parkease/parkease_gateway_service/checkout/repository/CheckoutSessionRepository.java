

package com.parkease.parkease_gateway_service.checkout.repository;

import com.parkease.parkease_gateway_service.checkout.entity.CheckoutSession;
import com.parkease.parkease_gateway_service.checkout.enums.CheckoutSessionStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CheckoutSessionRepository
        extends JpaRepository<CheckoutSession, Long> {

    Optional<CheckoutSession> findByTokenHash(String tokenHash);

    Optional<CheckoutSession> findByTokenHashAndStatus(
            String tokenHash,
            CheckoutSessionStatus status
    );

    Optional<CheckoutSession> findByGatewayTransaction_GatewayPaymentId(
            String gatewayPaymentId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT cs
            FROM CheckoutSession cs
            WHERE cs.tokenHash = :tokenHash
            """)
    Optional<CheckoutSession> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );
}
