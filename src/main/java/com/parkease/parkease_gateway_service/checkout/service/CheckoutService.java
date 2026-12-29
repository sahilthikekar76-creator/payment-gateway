
package com.parkease.parkease_gateway_service.checkout.service;

import com.parkease.parkease_gateway_service.checkout.dto.CheckoutDetailsResponse;
import com.parkease.parkease_gateway_service.checkout.dto.CheckoutPaymentRequest;
import com.parkease.parkease_gateway_service.checkout.dto.CheckoutPaymentResponse;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;

public interface CheckoutService {

    String createCheckoutSession(GatewayTransaction transaction);

    CheckoutDetailsResponse getCheckoutDetails(String token);

    CheckoutPaymentResponse processPayment(
            String token,
            CheckoutPaymentRequest request
    );
}

