package com.parkease.parkease_gateway_service.order.repository;

import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GatewayOrderRepository extends JpaRepository<GatewayOrder, Long> {

    Optional<GatewayOrder> findByGatewayOrderId(String gatewayOrderId);

    Optional<GatewayOrder> findByMerchantOrderIdAndMerchantId(
            String merchantOrderId,
            Long merchantId
    );

    Optional<GatewayOrder> findByIdempotencyKeyAndMerchantId(
            String idempotencyKey,
            Long merchantId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM GatewayOrder o WHERE o.gatewayOrderId = :gatewayOrderId")
    Optional<GatewayOrder> findByGatewayOrderIdForUpdate(
            @Param("gatewayOrderId") String gatewayOrderId
    );
}
