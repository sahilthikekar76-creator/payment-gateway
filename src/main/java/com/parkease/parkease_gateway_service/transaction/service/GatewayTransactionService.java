package com.parkease.parkease_gateway_service.transaction.service;

import com.parkease.parkease_gateway_service.transaction.dto.CreateGatewayTransactionRequest;
import com.parkease.parkease_gateway_service.transaction.dto.GatewayTransactionResponse;

public interface GatewayTransactionService {

    GatewayTransactionResponse createTransaction(
            String gatewayOrderId,
            CreateGatewayTransactionRequest request
    );
    GatewayTransactionResponse getTransaction(String gatewayPaymentId);
}
