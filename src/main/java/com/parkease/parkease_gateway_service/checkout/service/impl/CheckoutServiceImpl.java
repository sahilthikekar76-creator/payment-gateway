
package com.parkease.parkease_gateway_service.checkout.service.impl;

import com.parkease.parkease_gateway_service.checkout.dto.CheckoutDetailsResponse;
import com.parkease.parkease_gateway_service.checkout.dto.CheckoutPaymentRequest;
import com.parkease.parkease_gateway_service.checkout.dto.CheckoutPaymentResponse;
import com.parkease.parkease_gateway_service.checkout.dto.PreparedCheckoutResponse;
import com.parkease.parkease_gateway_service.checkout.entity.CheckoutSession;
import com.parkease.parkease_gateway_service.checkout.enums.CheckoutSessionStatus;
import com.parkease.parkease_gateway_service.checkout.repository.CheckoutSessionRepository;
import com.parkease.parkease_gateway_service.checkout.service.CheckoutService;
import com.parkease.parkease_gateway_service.checkout.service.CheckoutTokenService;
import com.parkease.parkease_gateway_service.checkout.service.CheckoutTransactionService;
import com.parkease.parkease_gateway_service.exception.CheckoutSessionCompletedException;
import com.parkease.parkease_gateway_service.exception.CheckoutSessionExpiredException;
import com.parkease.parkease_gateway_service.exception.InvalidCheckoutException;
import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import com.parkease.parkease_gateway_service.order.repository.GatewayOrderRepository;

import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentRequest;
import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentResponse;
import com.parkease.parkease_gateway_service.provider.enums.MockPaymentOutcome;
import com.parkease.parkease_gateway_service.provider.factory.PaymentProviderFactory;
import com.parkease.parkease_gateway_service.provider.mock.MockPaymentProvider;
import com.parkease.parkease_gateway_service.provider.strategy.PaymentProviderStrategy;
import com.parkease.parkease_gateway_service.transaction.service.PaymentStateService;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutSessionRepository checkoutSessionRepository;
    private final CheckoutTokenService checkoutTokenService;
    private final PaymentProviderFactory providerFactory;
    private final GatewayOrderRepository orderRepository;
    private final PaymentStateService paymentStateService;
    private final CheckoutTransactionService checkoutTransactionService;

    @Value("${app.checkout.base-url:http://localhost:8081/checkout}")
    private String checkoutBaseUrl;

    @Override
    @Transactional
    public String createCheckoutSession(GatewayTransaction transaction) {

        String token = checkoutTokenService.generateToken();
        String tokenHash = checkoutTokenService.hashToken(token);

        CheckoutSession session = CheckoutSession.builder()
                .gatewayTransaction(transaction)
                .tokenHash(tokenHash)
                .status(CheckoutSessionStatus.ACTIVE)
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .build();

        checkoutSessionRepository.save(session);

        return checkoutBaseUrl + "/" + token;
    }

    @Override
    @Transactional(readOnly = true)
    public CheckoutDetailsResponse getCheckoutDetails(String token) {

        String tokenHash = checkoutTokenService.hashToken(token);

        CheckoutSession session = checkoutSessionRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid checkout link")
                );

        validateSession(session);

        GatewayTransaction transaction = session.getGatewayTransaction();

        if (transaction.getStatus() != TransactionStatus.CREATED
                && transaction.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                    "This payment is no longer payable"
            );
        }

        return CheckoutDetailsResponse.builder()
                .businessName(
                        transaction.getGatewayOrder()
                                .getMerchant()
                                .getBusinessName()
                )
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .paymentMethod(transaction.getPaymentMethod())
                .paymentStatus(transaction.getStatus())
                .expiresAt(session.getExpiresAt())
                .build();
    }

    @Override
    public CheckoutPaymentResponse processPayment(
            String token,
            CheckoutPaymentRequest request
    ) {

        if (request == null || request.getMockPaymentOutcome() == null) {
            throw new IllegalArgumentException(
                    "Mock payment outcome is required"
            );
        }

        PreparedCheckoutResponse preparedCheckout =
                checkoutTransactionService.prepareCheckout(token);


        PaymentProviderStrategy provider =
                providerFactory.getProvider(preparedCheckout.getProvider());


        ProviderPaymentRequest providerRequest =
                ProviderPaymentRequest.builder()
                        .gatewayPaymentId(preparedCheckout.getGatewayPaymentId())
                        .gatewayOrderId(preparedCheckout.getGatewayOrderId())
                        .amount(preparedCheckout.getAmount())
                        .currency(preparedCheckout.getCurrency())
                        .paymentMethod(preparedCheckout.getPaymentMethod())
                        .build();


        ProviderPaymentResponse initiationResponse =
                provider.initiatePayment(providerRequest);

        checkoutTransactionService.saveProviderTransactionId(
                preparedCheckout.getGatewayPaymentId(),
                initiationResponse.getProviderTransactionId()
        );


        if (!(provider instanceof MockPaymentProvider mockProvider)) {
            throw new IllegalStateException(
                    "Mock simulation is only supported by MOCK provider"
            );
        }

        mockProvider.simulatePaymentOutcome(
                initiationResponse.getProviderTransactionId(),
                request.getMockPaymentOutcome()
        );


        ProviderPaymentResponse verificationResponse =
                provider.verifyPayment(
                        initiationResponse.getProviderTransactionId()
                );

        TransactionStatus finalStatus = verificationResponse.getStatus();

        if (finalStatus != TransactionStatus.CAPTURED
                && finalStatus != TransactionStatus.FAILED) {
            throw new IllegalStateException(
                    "Payment result is not final"
            );
        }

        checkoutTransactionService.completeCheckout(
                token,
                preparedCheckout.getGatewayPaymentId(),
                finalStatus
        );

        return CheckoutPaymentResponse.builder()
                .gatewayPaymentId(preparedCheckout.getGatewayPaymentId())
                .paymentStatus(finalStatus)
                .message(verificationResponse.getProviderMessage())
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
}
