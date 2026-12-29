package com.parkease.parkease_gateway_service.reconciliation.controller;

import com.parkease.parkease_gateway_service.reconciliation.service.ReconciliationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reconciliation")
@RequiredArgsConstructor
public class ReconciliationController {
    private final ReconciliationService reconciliationService;

    @PostMapping("/{gatewayPaymentId}")
    public ResponseEntity<String>reconcilePayment(@PathVariable String gatewayPaymentId){
        reconciliationService.reconcilePayment(gatewayPaymentId);
        return ResponseEntity.ok("Payment Reconciliation completed");
    }
}
