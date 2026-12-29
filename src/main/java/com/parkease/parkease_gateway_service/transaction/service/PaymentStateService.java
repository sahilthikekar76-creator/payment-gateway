
package com.parkease.parkease_gateway_service.transaction.service;

import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

public interface PaymentStateService {

    boolean isTransitionAllowed(
            TransactionStatus currentStatus,
            TransactionStatus nextStatus
    );
    void applyPaymentResult(
            String gatewayPaymentId,
            TransactionStatus nextStatus
    );
}

