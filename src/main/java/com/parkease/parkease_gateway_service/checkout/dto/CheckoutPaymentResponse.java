
package com.parkease.parkease_gateway_service.checkout.dto;

import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CheckoutPaymentResponse {

    private String gatewayPaymentId;

    private TransactionStatus paymentStatus;

    private String message;
}
