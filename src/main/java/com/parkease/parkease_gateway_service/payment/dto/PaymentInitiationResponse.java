package com.parkease.parkease_gateway_service.payment.dto;

import com.parkease.parkease_gateway_service.order.enums.OrderStatus;
import com.parkease.parkease_gateway_service.transaction.enums.TransactionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PaymentInitiationResponse {

    private String gatewayOrderId;

    private String gatewayPaymentId;

    private String merchantOrderId;

    private BigDecimal amount;

    private String currency;

    private OrderStatus orderStatus;

    private TransactionStatus transactionStatus;

    private String checkoutUrl;
}
