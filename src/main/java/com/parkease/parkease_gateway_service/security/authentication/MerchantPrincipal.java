package com.parkease.parkease_gateway_service.security.authentication;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MerchantPrincipal {

    private Long merchantId;

    private String merchantCode;

    private String businessName;
}
