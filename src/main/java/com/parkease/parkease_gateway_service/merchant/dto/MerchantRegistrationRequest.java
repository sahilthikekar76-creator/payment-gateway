package com.parkease.parkease_gateway_service.merchant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MerchantRegistrationRequest {

    @NotBlank(message = "Business name is required")
    @Size(max = 150)
    private String businessName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150)
    private String email;
}