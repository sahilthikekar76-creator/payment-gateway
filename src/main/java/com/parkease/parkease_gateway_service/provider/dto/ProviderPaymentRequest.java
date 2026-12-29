package com.parkease.parkease_gateway_service.provider.dto;

import com.parkease.parkease_gateway_service.transaction.enums.PaymentMethod;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProviderPaymentRequest {

    private String gatewayPaymentId;

    private String gatewayOrderId;

    private BigDecimal amount;

    private String currency;

    private PaymentMethod paymentMethod;
}
