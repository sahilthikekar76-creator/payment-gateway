package com.parkease.parkease_gateway_service.merchant.service;

import com.parkease.parkease_gateway_service.merchant.dto.MerchantRegistrationRequest;
import com.parkease.parkease_gateway_service.merchant.dto.MerchantResponse;
import com.parkease.parkease_gateway_service.merchant.entity.Merchant;

public interface MerchantService {
    MerchantResponse registerMerchant(MerchantRegistrationRequest request);
}
