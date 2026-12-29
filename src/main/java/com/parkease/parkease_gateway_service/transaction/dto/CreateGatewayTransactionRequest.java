package com.parkease.parkease_gateway_service.transaction.dto;

import com.parkease.parkease_gateway_service.transaction.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateGatewayTransactionRequest {

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
}