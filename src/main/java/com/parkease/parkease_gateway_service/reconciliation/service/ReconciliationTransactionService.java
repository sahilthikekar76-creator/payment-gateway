package com.parkease.parkease_gateway_service.reconciliation.service;

import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

public interface ReconciliationTransactionService {
    void completeReconciliation(String gatewayPaymentId, TransactionStatus providerReportedStatus);
    void recordReconciliationFailure(String gatewayPaymentId);
}
