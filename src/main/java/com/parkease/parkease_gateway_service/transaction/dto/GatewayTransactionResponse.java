package com.parkease.parkease_gateway_service.transaction.dto;

import com.parkease.parkease_gateway_service.provider.enums.PaymentProvider;
import com.parkease.parkease_gateway_service.transaction.enums.PaymentMethod;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class GatewayTransactionResponse {

    private String gatewayPaymentId;

    private String gatewayOrderId;

    private PaymentMethod paymentMethod;

    private PaymentProvider provider;

    private TransactionStatus status;

    private BigDecimal amount;

    private String currency;

    private String providerTransactionId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String checkoutUrl;
}