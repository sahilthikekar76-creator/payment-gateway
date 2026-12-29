package com.parkease.parkease_gateway_service.checkout.service;

import com.parkease.parkease_gateway_service.checkout.dto.PreparedCheckoutResponse;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

public interface CheckoutTransactionService {

    PreparedCheckoutResponse prepareCheckout(String token);
    void saveProviderTransactionId(
            String gatewayPaymentId,
            String providerTransactionId
    );
    void completeCheckout(
            String token,
            String gatewayPaymentId,
            TransactionStatus finalStatus
    );
}
