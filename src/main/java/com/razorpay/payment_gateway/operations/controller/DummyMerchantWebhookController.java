package com.razorpay.payment_gateway.operations.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class DummyMerchantWebhookController {

    @PostMapping("/success")
    public ResponseEntity<Void> handleWebhookSuccess(@RequestBody Map<String, Object> requestBody) {

        return ResponseEntity.noContent().build();
    }

}
