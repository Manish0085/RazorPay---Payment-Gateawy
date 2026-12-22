
package com.razorpay.payment_gateway.payment.controller;

import com.razorpay.payment_gateway.merchant.security.MerchantContext;
import com.razorpay.payment_gateway.payment.dto.request.CreateOrderRequest;
import com.razorpay.payment_gateway.payment.dto.response.OrderResponse;
import com.razorpay.payment_gateway.payment.dto.response.PaymentResponse;
import com.razorpay.payment_gateway.payment.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(
        name = "Order Management",
        description = "APIs for creating, retrieving, cancelling orders and managing order payments."
)
public class OrderController {

    OrderService orderService;
    MerchantContext merchantContext;

    @PostMapping
    @Operation(
            summary = "Create order",
            description = "Creates a new payment order for the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Order created successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid order request."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "403", description = "Merchant is not authorized to create orders."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<OrderResponse> create(
            @Valid @RequestBody CreateOrderRequest request
    ) {
        UUID merchantId = merchantContext.getMerchantId();

        log.info("Order creation initiated for merchantId={}", merchantId);

        OrderResponse response = orderService.create(merchantId, request);

        log.info("Order created successfully for merchantId={}, orderId={}",
                merchantId, response.id());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{orderId}")
    @Operation(
            summary = "Get order by ID",
            description = "Retrieves an order belonging to the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order retrieved successfully."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "404", description = "Order not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<OrderResponse> getById(
            @Parameter(
                    description = "Unique identifier of the order.",
                    required = true
            )
            @PathVariable UUID orderId
    ) {
        UUID merchantId = merchantContext.getMerchantId();

        log.debug("Fetching order for merchantId={}, orderId={}",
                merchantId, orderId);

        OrderResponse response = orderService.getByID(merchantId, orderId);

        log.info("Order retrieved successfully for merchantId={}, orderId={}",
                merchantId, orderId);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{orderId}")
    @Operation(
            summary = "Cancel order",
            description = "Cancels an order belonging to the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order cancelled successfully."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "404", description = "Order not found."),
            @ApiResponse(responseCode = "409", description = "Order cannot be cancelled in its current state."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<OrderResponse> cancel(
            @Parameter(
                    description = "Unique identifier of the order to cancel.",
                    required = true
            )
            @PathVariable UUID orderId
    ) {
        UUID merchantId = merchantContext.getMerchantId();

        log.info("Order cancellation initiated for merchantId={}, orderId={}",
                merchantId, orderId);

        OrderResponse response = orderService.cancel(merchantId, orderId);

        log.info("Order cancelled successfully for merchantId={}, orderId={}",
                merchantId, orderId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}/payments")
    @Operation(
            summary = "List order payments",
            description = "Retrieves all payment attempts associated with an order belonging to the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order payments retrieved successfully."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "404", description = "Order not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<List<PaymentResponse>> listPayments(
            @Parameter(
                    description = "Unique identifier of the order.",
                    required = true
            )
            @PathVariable UUID orderId
    ) {
        UUID merchantId = merchantContext.getMerchantId();

        log.debug("Fetching payments for merchantId={}, orderId={}",
                merchantId, orderId);

        List<PaymentResponse> payments =
                orderService.listPayments(merchantId, orderId);

        log.info("Order payments retrieved for merchantId={}, orderId={}, count={}",
                merchantId, orderId, payments.size());

        return ResponseEntity.ok(payments);
    }
}
