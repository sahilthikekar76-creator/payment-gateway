
package com.parkease.parkease_gateway_service.order.service.impl;

import com.parkease.parkease_gateway_service.merchant.entity.Merchant;
import com.parkease.parkease_gateway_service.merchant.enums.MerchantStatus;
import com.parkease.parkease_gateway_service.merchant.repository.MerchantRepository;
import com.parkease.parkease_gateway_service.order.dto.CreateGatewayOrderRequest;
import com.parkease.parkease_gateway_service.order.dto.GatewayOrderResponse;
import com.parkease.parkease_gateway_service.order.entity.GatewayOrder;
import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import com.parkease.parkease_gateway_service.order.repository.GatewayOrderRepository;
import com.parkease.parkease_gateway_service.order.service.GatewayOrderService;
import com.parkease.parkease_gateway_service.security.authentication.MerchantPrincipal;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GatewayOrderServiceImpl implements GatewayOrderService {

    private final GatewayOrderRepository orderRepository;
    private final MerchantRepository merchantRepository;

    @Override
    @Transactional
    public GatewayOrderResponse createOrder(
            CreateGatewayOrderRequest request,
            String idempotencyKey
    ) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        MerchantPrincipal merchantPrincipal =
                (MerchantPrincipal) authentication.getPrincipal();

        Long merchantId = merchantPrincipal.getMerchantId();

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency key is required"
            );
        }

        if (idempotencyKey.length() > 100) {
            throw new IllegalArgumentException(
                    "Idempotency key is too long"
            );
        }


        Optional<GatewayOrder> existingOrder =
                orderRepository.findByIdempotencyKeyAndMerchantId(
                        idempotencyKey,
                        merchantId
                );

        if (existingOrder.isPresent()) {

            GatewayOrder existing = existingOrder.get();

            if (!existing.getMerchantOrderId()
                    .equals(request.getMerchantOrderId())
                    || existing.getAmount().compareTo(request.getAmount()) != 0
                    || !existing.getCurrency()
                    .equalsIgnoreCase(request.getCurrency())) {

                throw new IllegalArgumentException(
                        "Idempotency key reused with different request data"
                );
            }

            return mapToResponse(existing);
        }

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Merchant not found"
                ));


        if (merchant.getStatus() != MerchantStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Merchant account is inactive"
            );
        }

        GatewayOrder gatewayOrder = GatewayOrder.builder()
                .gatewayOrderId(generateGatewayOrderId())
                .merchant(merchant)
                .merchantOrderId(request.getMerchantOrderId())
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase(Locale.ROOT))
                .status(OrderStatus.CREATED)
                .idempotencyKey(idempotencyKey)
                .build();

        GatewayOrder savedOrder =
                orderRepository.save(gatewayOrder);


        return mapToResponse(savedOrder);
    }


    private String generateGatewayOrderId() {

        return "GO_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase(Locale.ROOT);
    }

    private GatewayOrderResponse mapToResponse(GatewayOrder order) {

        return GatewayOrderResponse.builder()
                .gatewayOrderId(order.getGatewayOrderId())
                .merchantOrderId(order.getMerchantOrderId())
                .amount(order.getAmount())
                .currency(order.getCurrency())
                .status(order.getStatus())
                .checkoutUrl(order.getCheckoutUrl())
                .createdAt(order.getCreatedAt())
                .expiresAt(order.getExpiresAt())
                .build();
    }
}
