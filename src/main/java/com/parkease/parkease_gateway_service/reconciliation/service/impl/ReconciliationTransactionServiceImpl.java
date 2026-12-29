package com.parkease.parkease_gateway_service.reconciliation.service.impl;

import com.parkease.parkease_gateway_service.reconciliation.entity.ReconciliationRecord;
import com.parkease.parkease_gateway_service.reconciliation.enums.ReconciliationStatus;
import com.parkease.parkease_gateway_service.reconciliation.repository.ReconciliationRecordRepository;
import com.parkease.parkease_gateway_service.reconciliation.service.ReconciliationTransactionService;
import com.parkease.parkease_gateway_service.reconciliation.util.ReconciliationBackoff;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import com.parkease.parkease_gateway_service.transaction.repository.GatewayTransactionRepository;
import com.parkease.parkease_gateway_service.transaction.service.PaymentStateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReconciliationTransactionServiceImpl  implements ReconciliationTransactionService {

    private final GatewayTransactionRepository gatewayTransactionRepository;
    private final PaymentStateService paymentStateService;
    private final ReconciliationRecordRepository reconciliationRecordRepository;
    @Override
    @Transactional
    public void completeReconciliation(String gatewayPaymentId, TransactionStatus providerReportedStatus) {
        GatewayTransaction transaction=gatewayTransactionRepository.findByGatewayPaymentIdForUpdate(gatewayPaymentId)
                .orElseThrow(()->new RuntimeException("Payment not found"));

        TransactionStatus previousStatus=transaction.getStatus();
        //provider responding rest the retry failure count
        transaction.setReconciliationAttempts(0);
        transaction.setLastReconciliationAt(LocalDateTime.now());

        if(previousStatus==providerReportedStatus){
            saveReconciliationRecord(
                    transaction,
                    previousStatus,
                    providerReportedStatus,
                    previousStatus,
                    ReconciliationStatus.MATCHED,
                    "Gateway and provider status match"
            );
            return;
        }
        //if transition is allowed
        if(paymentStateService.isTransitionAllowed(previousStatus,providerReportedStatus)){
            paymentStateService.applyPaymentResult(
                    gatewayPaymentId,
                    providerReportedStatus
            );
            saveReconciliationRecord(
                    transaction,
                    previousStatus,
                    providerReportedStatus,
                    transaction.getStatus(),
                    ReconciliationStatus.RECONCILED,
                    "Payment status successfully reconciled"
            );
            return;
        }
        //if transition is not allowed
        saveReconciliationRecord(transaction,
                previousStatus,
                providerReportedStatus,
                previousStatus,
                ReconciliationStatus.PENDING_REVIEW,
                "Provider status conflicts with current payment state");
    }

    @Override
    public void recordReconciliationFailure(String gatewayPaymentId) {
        GatewayTransaction transaction=gatewayTransactionRepository.findByGatewayPaymentIdForUpdate(gatewayPaymentId)
                .orElseThrow(()->new RuntimeException("Payment not found"));

        int attempts=transaction.getReconciliationAttempts()+1;
        transaction.setReconciliationAttempts(attempts);

        LocalDateTime now=LocalDateTime.now();
        transaction.setLastReconciliationAt(now);

        Duration delay= ReconciliationBackoff.getDelay(attempts);
        if(delay==null){
            //max retry attempt exhausted
            transaction.setNextReconciliationAt(null);

            saveReconciliationRecord(transaction,
                    transaction.getStatus(),
                    null,
                    transaction.getStatus(),
                    ReconciliationStatus.PENDING_REVIEW,
                    "Maximum reconciliation retry attempts exhausted."
            );

        }else{
            transaction.setNextReconciliationAt(now.plus(delay));
        }

    }

    private void saveReconciliationRecord(GatewayTransaction transaction,
                                          TransactionStatus previousStatus,
                                          TransactionStatus providerReportedStatus,
                                          TransactionStatus finalStatus,
                                          ReconciliationStatus reconciliationStatus,
                                          String message){
        ReconciliationRecord reconciliationRecord=ReconciliationRecord.builder()
                .gatewayTransaction(transaction)
                .previousGatewayStatus(previousStatus)
                .providerReportedStatus(providerReportedStatus)
                .finalGatewayStatus(finalStatus)
                .reconciliationStatus(reconciliationStatus)
                .message(message)
                .checkedAt(LocalDateTime.now())
                .build();
        reconciliationRecordRepository.save(reconciliationRecord);
    }
}
