
package com.razorpay.payment_gateway.payment.dto.response;

import com.razorpay.payment_gateway.common.entity.Money;
import com.razorpay.payment_gateway.common.enums.OrderStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Schema(
        name = "OrderResponse",
        description = "Response containing payment order details."
)
public record OrderResponse(

        @Schema(
                description = "Unique identifier of the order.",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "Unique identifier of the merchant who created the order.",
                example = "550e8400-e29b-41d4-a716-446655440001"
        )
        UUID merchantId,

        @Schema(
                description = "Unique identifier of the associated customer.",
                example = "550e8400-e29b-41d4-a716-446655440002",
                nullable = true
        )
        UUID customerId,

        @Schema(
                description = "Merchant-provided receipt reference.",
                example = "receipt_12345"
        )
        String receipt,

        @Valid
        @Schema(
                description = "Order amount and currency details."
        )
        Money money,

        @Schema(
                description = "Current status of the payment order.",
                implementation = OrderStatus.class,
                example = "CREATED"
        )
        OrderStatus status,

        @Schema(
                description = "Number of payment attempts made for this order.",
                example = "0"
        )
        Integer attempts,

        @Schema(
                description = "Additional merchant-defined metadata associated with the order."
        )
        Map<String, Object> notes,

        @Schema(
                description = "Order expiration timestamp.",
                example = "2026-12-22T10:30:00Z",
                nullable = true
        )
        Instant expiresAt,

        @Schema(
                description = "Timestamp when the order was created.",
                example = "2026-12-21T10:30:00Z"
        )
        Instant createdAt

) {
}
