package com.parkease.parkease_gateway_service.checkout.dto;

import com.parkease.parkease_gateway_service.provider.enums.PaymentProvider;
import com.parkease.parkease_gateway_service.transaction.enums.PaymentMethod;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class PreparedCheckoutResponse {

    private String gatewayPaymentId;

    private String gatewayOrderId;

    private BigDecimal amount;

    private String currency;

    private PaymentMethod paymentMethod;

    private PaymentProvider provider;
}