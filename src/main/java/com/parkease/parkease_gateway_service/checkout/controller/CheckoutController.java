
package com.parkease.parkease_gateway_service.checkout.controller;

import com.parkease.parkease_gateway_service.checkout.dto.CheckoutDetailsResponse;
import com.parkease.parkease_gateway_service.checkout.dto.CheckoutPaymentRequest;
import com.parkease.parkease_gateway_service.checkout.dto.CheckoutPaymentResponse;
import com.parkease.parkease_gateway_service.checkout.service.CheckoutService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    // Display checkout page
    @GetMapping("/checkout/{token}")
    public String showCheckoutPage(
            @PathVariable String token,
            Model model
    ) {

        CheckoutDetailsResponse checkoutDetails =
                checkoutService.getCheckoutDetails(token);

        model.addAttribute("checkout", checkoutDetails);
        model.addAttribute("token", token);
        model.addAttribute(
                "paymentRequest",
                new CheckoutPaymentRequest()
        );

        return "checkout";
    }

    // Process customer payment
    @PostMapping("/checkout/{token}/pay")
    public String processPayment(
            @PathVariable String token,
            @Valid @ModelAttribute("paymentRequest")
            CheckoutPaymentRequest request,
            Model model
    ) {

        CheckoutPaymentResponse response =
                checkoutService.processPayment(token, request);

        model.addAttribute("paymentResult", response);

        return "checkout-result";
    }
}
