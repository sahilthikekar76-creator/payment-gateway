

package com.parkease.parkease_gateway_service.provider.mock;

import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentRequest;
import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentResponse;
import com.parkease.parkease_gateway_service.provider.enums.MockPaymentOutcome;
import com.parkease.parkease_gateway_service.provider.enums.PaymentProvider;
import com.parkease.parkease_gateway_service.provider.strategy.PaymentProviderStrategy;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class MockPaymentProvider implements PaymentProviderStrategy {

    private final ConcurrentMap<String, TransactionStatus> paymentStatuses =
            new ConcurrentHashMap<>();

    @Override
    public PaymentProvider getProvider() {
        return PaymentProvider.MOCK;
    }

    // Step 1: Initiate payment
    @Override
    public ProviderPaymentResponse initiatePayment(
            ProviderPaymentRequest request
    ) {

        String providerTransactionId =
                "MOCK_TXN_" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase();

        paymentStatuses.put(
                providerTransactionId,
                TransactionStatus.PENDING
        );

        return ProviderPaymentResponse.builder()
                .providerTransactionId(providerTransactionId)
                .status(TransactionStatus.PENDING)
                .providerMessage("Mock payment initiated successfully")
                .build();
    }

    // Step 2: Simulate provider's payment result
    public void simulatePaymentOutcome(
            String providerTransactionId,
            MockPaymentOutcome outcome
    ) {

        if (!paymentStatuses.containsKey(providerTransactionId)) {
            throw new IllegalArgumentException(
                    "Mock provider transaction not found"
            );
        }

        TransactionStatus status =
                outcome == MockPaymentOutcome.SUCCESS
                        ? TransactionStatus.CAPTURED
                        : TransactionStatus.FAILED;

        paymentStatuses.put(providerTransactionId, status);
    }

    // Step 3: Verify payment with mock provider
    @Override
    public ProviderPaymentResponse verifyPayment(
            String providerTransactionId
    ) {

        TransactionStatus status =
                paymentStatuses.get(providerTransactionId);

        if (status == null) {
            throw new IllegalArgumentException(
                    "Mock provider transaction not found"
            );
        }

        return ProviderPaymentResponse.builder()
                .providerTransactionId(providerTransactionId)
                .status(status)
                .providerMessage(
                        status == TransactionStatus.CAPTURED
                                ? "Mock payment successful"
                                : status == TransactionStatus.FAILED
                                ? "Mock payment failed"
                                : "Payment is still pending"
                )
                .build();
    }
}
