package com.parkease.parkease_gateway_service.webhook.dto;

import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProviderWebhookRequest {

    private String eventId;

    private String eventType;

    private String gatewayPaymentId;

    private String providerTransactionId;

    private TransactionStatus paymentStatus;

    private BigDecimal amount;

    private String currency;
}
