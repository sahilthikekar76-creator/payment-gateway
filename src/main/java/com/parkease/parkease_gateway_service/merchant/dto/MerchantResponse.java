package com.parkease.parkease_gateway_service.merchant.dto;

import com.parkease.parkease_gateway_service.merchant.enums.MerchantStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MerchantResponse {

    private Long id;
    private String businessName;
    private String merchantCode;
    private String email;
    private MerchantStatus status;
    private LocalDateTime createdAt;
}
