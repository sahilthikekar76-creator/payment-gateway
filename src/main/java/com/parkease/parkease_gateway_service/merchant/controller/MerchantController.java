package com.parkease.parkease_gateway_service.merchant.controller;

import com.parkease.parkease_gateway_service.merchant.dto.MerchantRegistrationRequest;
import com.parkease.parkease_gateway_service.merchant.dto.MerchantResponse;
import com.parkease.parkease_gateway_service.merchant.service.MerchantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MerchantResponse registerMerchant(
            @Valid @RequestBody MerchantRegistrationRequest request) {

        return merchantService.registerMerchant(request);
    }
}
