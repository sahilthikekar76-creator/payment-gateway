package com.parkease.parkease_gateway_service.provider.strategy;

import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentRequest;
import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentResponse;
import com.parkease.parkease_gateway_service.provider.enums.PaymentProvider;

public interface PaymentProviderStrategy {

    PaymentProvider getProvider();

    ProviderPaymentResponse initiatePayment(
            ProviderPaymentRequest request
    );
    ProviderPaymentResponse verifyPayment(
            String providerTransactionId
    );
}