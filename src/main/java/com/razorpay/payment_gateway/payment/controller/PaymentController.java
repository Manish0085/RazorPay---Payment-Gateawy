
package com.razorpay.payment_gateway.payment.controller;

import com.razorpay.payment_gateway.merchant.security.MerchantContext;
import com.razorpay.payment_gateway.payment.dto.request.PaymentInitRequest;
import com.razorpay.payment_gateway.payment.dto.response.PaymentResponse;
import com.razorpay.payment_gateway.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/payments")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Validated
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "APIs for initiating and capturing payments")
public class PaymentController {

    PaymentService paymentService;
    MerchantContext merchantContext;

    @PostMapping
    @Operation(
            summary = "Initiate a payment",
            description = "Creates a new payment for the authenticated merchant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment successfully initiated"),
            @ApiResponse(responseCode = "400", description = "Invalid payment request"),
            @ApiResponse(responseCode = "401", description = "Merchant authentication failed"),
            @ApiResponse(responseCode = "404", description = "Merchant or associated resource not found"),
            @ApiResponse(responseCode = "409", description = "Payment conflict"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<PaymentResponse> initiate(
            @Valid @RequestBody PaymentInitRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.initiate(merchantContext.getMerchantId(), request));
    }

    @PostMapping("/{paymentId}/capture")
    @Operation(
            summary = "Capture a payment",
            description = "Captures an authorized payment belonging to the authenticated merchant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Payment successfully captured"),
            @ApiResponse(responseCode = "400", description = "Invalid payment ID or payment state"),
            @ApiResponse(responseCode = "401", description = "Merchant authentication failed"),
            @ApiResponse(responseCode = "404", description = "Payment not found"),
            @ApiResponse(responseCode = "409", description = "Payment cannot be captured in its current state"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<PaymentResponse> capture(
            @Parameter(description = "Unique identifier of the payment", required = true)
            @PathVariable UUID paymentId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.capture(merchantContext.getMerchantId(), paymentId));
    }
}
