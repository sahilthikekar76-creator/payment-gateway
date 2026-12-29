package com.parkease.parkease_gateway_service.reconciliation.service.impl;

import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentResponse;
import com.parkease.parkease_gateway_service.provider.factory.PaymentProviderFactory;
import com.parkease.parkease_gateway_service.provider.strategy.PaymentProviderStrategy;
import com.parkease.parkease_gateway_service.reconciliation.service.ReconciliationService;
import com.parkease.parkease_gateway_service.reconciliation.service.ReconciliationTransactionService;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import com.parkease.parkease_gateway_service.transaction.repository.GatewayTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReconciliationServiceImpl implements ReconciliationService{

    private final GatewayTransactionRepository transactionRepository;
    private final PaymentProviderFactory providerFactory;
    private final ReconciliationTransactionService reconciliationTransactionService;

    @Override
    public void reconcilePayment(String gatewayPaymentId) {

        GatewayTransaction transaction = transactionRepository
                .findByGatewayPaymentId(gatewayPaymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment transaction not found")
                );

        PaymentProviderStrategy provider =
                providerFactory.getProvider(transaction.getProvider());

        String providerTransactionId=transaction.getProviderTransactionId();
        if(providerTransactionId==null || providerTransactionId.isBlank()){
            throw new IllegalStateException("Provider transaction ID is missing");
        }

        ProviderPaymentResponse providerResponse ;
        try{
            providerResponse=provider.verifyPayment(providerTransactionId);
            if(providerResponse==null || providerResponse.getStatus()==null){
                throw new IllegalStateException("Provider returned an invalid payment status");
            }
        } catch (Exception e) {
            reconciliationTransactionService.recordReconciliationFailure(gatewayPaymentId);
            throw e;
        }


        reconciliationTransactionService.completeReconciliation(
                gatewayPaymentId,
                providerResponse.getStatus()
        );
    }
}
