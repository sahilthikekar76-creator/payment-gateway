
package com.parkease.parkease_gateway_service.checkout.dto;

import com.parkease.parkease_gateway_service.transaction.enums.PaymentMethod;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CheckoutDetailsResponse {

    private String businessName;

    private BigDecimal amount;

    private String currency;

    private PaymentMethod paymentMethod;

    private TransactionStatus paymentStatus;

    private LocalDateTime expiresAt;
}

