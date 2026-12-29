package com.parkease.parkease_gateway_service.checkout.service.impl;

import com.parkease.parkease_gateway_service.checkout.dto.PreparedCheckoutResponse;
import com.parkease.parkease_gateway_service.checkout.entity.CheckoutSession;
import com.parkease.parkease_gateway_service.checkout.enums.CheckoutSessionStatus;
import com.parkease.parkease_gateway_service.checkout.repository.CheckoutSessionRepository;
import com.parkease.parkease_gateway_service.checkout.service.CheckoutTokenService;
import com.parkease.parkease_gateway_service.checkout.service.CheckoutTransactionService;

import com.parkease.parkease_gateway_service.exception.CheckoutSessionCompletedException;
import com.parkease.parkease_gateway_service.exception.CheckoutSessionExpiredException;
import com.parkease.parkease_gateway_service.exception.InvalidCheckoutException;

import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import com.parkease.parkease_gateway_service.order.repository.GatewayOrderRepository;

import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import com.parkease.parkease_gateway_service.transaction.repository.GatewayTransactionRepository;
import com.parkease.parkease_gateway_service.transaction.service.PaymentStateService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CheckoutTransactionServiceImpl implements CheckoutTransactionService {

    private final CheckoutSessionRepository checkoutSessionRepository;
    private final CheckoutTokenService checkoutTokenService;
    private final GatewayTransactionRepository transactionRepository;
    private final GatewayOrderRepository orderRepository;
    private final PaymentStateService paymentStateService;

    @Override
    @Transactional
    public PreparedCheckoutResponse prepareCheckout(String token) {

        // 1. Hash the checkout token
        String tokenHash = checkoutTokenService.hashToken(token);

        // 2. Find and lock checkout session
        CheckoutSession session = checkoutSessionRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid checkout link")
                );

        // 3. Validate checkout session
        validateSession(session);

        // 4. Get and lock payment transaction
        String gatewayPaymentId = session.getGatewayTransaction()
                .getGatewayPaymentId();

        GatewayTransaction transaction = transactionRepository
                .findByGatewayPaymentIdForUpdate(gatewayPaymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment transaction not found")
                );

        // 5. Validate transaction status
        if (transaction.getStatus() != TransactionStatus.CREATED) {
            throw new IllegalStateException(
                    "This payment has already been started or processed"
            );
        }

        // 6. Lock associated order
        GatewayOrder order = orderRepository
                .findByGatewayOrderIdForUpdate(
                        transaction.getGatewayOrder().getGatewayOrderId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Gateway order not found")
                );

        // 7. Validate order status
        if (order.getStatus() != OrderStatus.PENDING
                && order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException(
                    "This order cannot accept payment"
            );
        }

        // 8. Move payment to PENDING
        paymentStateService.applyPaymentResult(
                transaction.getGatewayPaymentId(),
                TransactionStatus.PENDING
        );

        // 9. Return required provider details
        return PreparedCheckoutResponse.builder()
                .gatewayPaymentId(transaction.getGatewayPaymentId())
                .gatewayOrderId(order.getGatewayOrderId())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .paymentMethod(transaction.getPaymentMethod())
                .provider(transaction.getProvider())
                .build();
    }

    private void validateSession(CheckoutSession session) {

        if (session.getStatus() == CheckoutSessionStatus.COMPLETED) {
            throw new CheckoutSessionCompletedException(
                    "This checkout session has already been completed."
            );
        }

        if (session.getStatus() == CheckoutSessionStatus.EXPIRED
                || !session.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new CheckoutSessionExpiredException(
                    "This checkout session has expired."
            );
        }

        if (session.getStatus() != CheckoutSessionStatus.ACTIVE) {
            throw new InvalidCheckoutException(
                    "This checkout session is no longer available."
            );
        }
    }
    @Override
    @Transactional
    public void saveProviderTransactionId(
            String gatewayPaymentId,
            String providerTransactionId
    ) {
        GatewayTransaction transaction = transactionRepository
                .findByGatewayPaymentIdForUpdate(gatewayPaymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment transaction not found")
                );

        transaction.setProviderTransactionId(providerTransactionId);
    }
    @Override
    @Transactional
    public void completeCheckout(
            String token,
            String gatewayPaymentId,
            TransactionStatus finalStatus
    ) {
        String tokenHash = checkoutTokenService.hashToken(token);

        CheckoutSession session = checkoutSessionRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid checkout link")
                );

        if (!session.getGatewayTransaction()
                .getGatewayPaymentId()
                .equals(gatewayPaymentId)) {
            throw new IllegalStateException(
                    "Checkout session does not belong to this payment"
            );
        }

        if (session.getStatus() != CheckoutSessionStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Checkout session is not active"
            );
        }

        paymentStateService.applyPaymentResult(
                gatewayPaymentId,
                finalStatus
        );

        session.setStatus(CheckoutSessionStatus.COMPLETED);
        session.setCompletedAt(LocalDateTime.now());
    }
}