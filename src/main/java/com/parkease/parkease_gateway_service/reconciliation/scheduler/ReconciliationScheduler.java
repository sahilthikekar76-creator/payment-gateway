package com.parkease.parkease_gateway_service.reconciliation.scheduler;

import com.parkease.parkease_gateway_service.reconciliation.service.ReconciliationService;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import com.parkease.parkease_gateway_service.transaction.repository.GatewayTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReconciliationScheduler {
    private final ReconciliationService reconciliationService;
    private final GatewayTransactionRepository gatewayTransactionRepository;
    @Scheduled(fixedDelay = 300000)
    public void reconcilePayments(){
        log.info("Starting scheduled reconciliation");

        List<GatewayTransaction>transactions=gatewayTransactionRepository
                .findEligibleForReconciliation(
                        List.of(
                                TransactionStatus.PENDING,
                                TransactionStatus.AUTHORIZED
                        ),
                        5,
                        LocalDateTime.now()
                );
        log.info("Found{}transactions for reconciliation",transactions.size());

        for(GatewayTransaction transaction:transactions){
            try{
                reconciliationService.reconcilePayment(transaction.getGatewayPaymentId());

                log.info("Reconciliation completed for payment:{}",transaction.getGatewayPaymentId());

            }catch (Exception exception){
                log.error("Reconciliation failed for payment:{}",
                        transaction.getGatewayPaymentId(),
                        exception);
            }
        }
        log.info("Schedule reconciliation finished");
    }

}
