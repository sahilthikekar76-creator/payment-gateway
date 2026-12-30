package com.parkease.parkease_gateway_service.payment.service;

import com.parkease.parkease_gateway_service.payment.dto.PaymentInitiationRequest;
import com.parkease.parkease_gateway_service.payment.dto.PaymentInitiationResponse;

public interface PaymentInitiationService {

    PaymentInitiationResponse initiatePayment(
            PaymentInitiationRequest request,
            String idempotencyKey
    );
}
