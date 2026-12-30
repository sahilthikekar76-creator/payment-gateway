package com.parkease.parkease_gateway_service.payment.dto;

import com.parkease.parkease_gateway_service.transaction.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentInitiationRequest {

    @NotBlank
    @Size(max = 100)
    private String merchantOrderId;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank
    private String currency;

    @NotNull
    private PaymentMethod paymentMethod;
}
