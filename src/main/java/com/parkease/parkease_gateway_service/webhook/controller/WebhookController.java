package com.parkease.parkease_gateway_service.webhook.controller;

import com.parkease.parkease_gateway_service.webhook.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping("/{provider}")
    public ResponseEntity<Void> receiveWebhook(
            @PathVariable String provider,
            @RequestBody String payload,
            @RequestHeader("X-Webhook-Signature") String signature
    ) {
        webhookService.processWebhook(provider, payload, signature);

        return ResponseEntity.ok().build();
    }
}
