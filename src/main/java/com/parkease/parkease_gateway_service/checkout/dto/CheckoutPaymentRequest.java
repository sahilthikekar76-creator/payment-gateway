
package com.parkease.parkease_gateway_service.checkout.dto;

import com.parkease.parkease_gateway_service.provider.enums.MockPaymentOutcome;

import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class CheckoutPaymentRequest {

    @NotNull(message = "Payment outcome is required")
    private MockPaymentOutcome mockPaymentOutcome;
}

