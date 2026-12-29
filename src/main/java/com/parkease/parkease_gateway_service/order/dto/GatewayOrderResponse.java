package com.parkease.parkease_gateway_service.order.dto;

import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class GatewayOrderResponse {

    private String gatewayOrderId;
    private String merchantOrderId;
    private BigDecimal amount;
    private String currency;
    private OrderStatus status;
    private String checkoutUrl;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
