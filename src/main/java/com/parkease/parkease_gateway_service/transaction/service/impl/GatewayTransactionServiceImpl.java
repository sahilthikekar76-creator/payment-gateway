package com.parkease.parkease_gateway_service.transaction.service.impl;

import com.parkease.parkease_gateway_service.checkout.service.CheckoutService;
import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import com.parkease.parkease_gateway_service.order.repository.GatewayOrderRepository;
import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentRequest;
import com.parkease.parkease_gateway_service.provider.dto.ProviderPaymentResponse;
import com.parkease.parkease_gateway_service.provider.enums.PaymentProvider;
import com.parkease.parkease_gateway_service.provider.factory.PaymentProviderFactory;
import com.parkease.parkease_gateway_service.security.authentication.MerchantPrincipal;
import com.parkease.parkease_gateway_service.transaction.dto.CreateGatewayTransactionRequest;
import com.parkease.parkease_gateway_service.transaction.dto.GatewayTransactionResponse;
import com.parkease.parkease_gateway_service.transaction.entity.GatewayTransaction;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import com.parkease.parkease_gateway_service.transaction.repository.GatewayTransactionRepository;
import com.parkease.parkease_gateway_service.transaction.service.GatewayTransactionService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GatewayTransactionServiceImpl implements GatewayTransactionService {

    private final GatewayOrderRepository orderRepository;
    private final GatewayTransactionRepository transactionRepository;
    private final CheckoutService checkoutService;

    @Override
    @Transactional
    public GatewayTransactionResponse createTransaction(
            String gatewayOrderId,
            CreateGatewayTransactionRequest request
    ) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        MerchantPrincipal merchantPrincipal =
                (MerchantPrincipal) authentication.getPrincipal();

        Long merchantId = merchantPrincipal.getMerchantId();


        GatewayOrder order = orderRepository
                .findByGatewayOrderIdForUpdate(gatewayOrderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Gateway order not found")
                );


        if (!order.getMerchant().getId().equals(merchantId)) {
            throw new IllegalArgumentException(
                    "You are not authorized to access this order"
            );
        }


        if (order.getStatus() != OrderStatus.CREATED
                && order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "This order cannot accept another payment attempt"
            );
        }


        boolean unresolvedAttemptExists =
                transactionRepository.existsByGatewayOrder_IdAndStatusIn(
                        order.getId(),
                        EnumSet.of(
                                TransactionStatus.CREATED,
                                TransactionStatus.PENDING,
                                TransactionStatus.AUTHORIZED
                        )
                );

        if (unresolvedAttemptExists) {
            throw new IllegalStateException(
                    "A previous payment attempt is still unresolved"
            );
        }


        String gatewayPaymentId = generateGatewayPaymentId();


        PaymentProvider selectedProvider = PaymentProvider.MOCK;


        GatewayTransaction transaction = GatewayTransaction.builder()
                .gatewayPaymentId(gatewayPaymentId)
                .gatewayOrder(order)
                .paymentMethod(request.getPaymentMethod())
                .provider(selectedProvider)
                .status(TransactionStatus.CREATED)
                .amount(order.getAmount())
                .currency(order.getCurrency().toUpperCase(Locale.ROOT))
                .build();

        GatewayTransaction savedTransaction =
                transactionRepository.save(transaction);

        order.setStatus(OrderStatus.PENDING);

        String checkoutUrl =
                checkoutService.createCheckoutSession(savedTransaction);

        savedTransaction.setCheckoutUrl(checkoutUrl);

        return mapToResponse(savedTransaction);
    }

    private String generateGatewayPaymentId() {
        return "GP_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase(Locale.ROOT);
    }

    private GatewayTransactionResponse mapToResponse(
            GatewayTransaction transaction
    ) {
        return GatewayTransactionResponse.builder()
                .gatewayPaymentId(transaction.getGatewayPaymentId())
                .gatewayOrderId(
                        transaction.getGatewayOrder().getGatewayOrderId()
                )
                .paymentMethod(transaction.getPaymentMethod())
                .provider(transaction.getProvider())
                .status(transaction.getStatus())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .providerTransactionId(
                        transaction.getProviderTransactionId()
                )
                .checkoutUrl(transaction.getCheckoutUrl())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public GatewayTransactionResponse getTransaction(String gatewayPaymentId) {

        GatewayTransaction transaction = transactionRepository
                .findByGatewayPaymentId(gatewayPaymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found")
                );

        return mapToResponse(transaction);
    }
}