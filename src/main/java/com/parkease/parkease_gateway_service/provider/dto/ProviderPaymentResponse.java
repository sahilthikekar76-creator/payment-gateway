package com.parkease.parkease_gateway_service.provider.dto;

import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProviderPaymentResponse {

    private String providerTransactionId;

    private TransactionStatus status;

    private String providerMessage;
}