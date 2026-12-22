
package com.razorpay.payment_gateway.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.razorpay.payment_gateway.common.entity.Money;
import com.razorpay.payment_gateway.common.enums.PaymentMethod;
import com.razorpay.payment_gateway.common.enums.PaymentStatus;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        name = "PaymentResponse",
        description = "Response containing payment transaction details and status."
)
public record PaymentResponse(

        @Schema(
                description = "Unique identifier of the payment.",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "Unique identifier of the merchant associated with the payment.",
                example = "550e8400-e29b-41d4-a716-446655440001"
        )
        UUID merchantId,

        @Schema(
                description = "Unique identifier of the associated order.",
                example = "550e8400-e29b-41d4-a716-446655440002"
        )
        UUID orderId,

        @Schema(
                description = "Payment amount and currency information."
        )
        Money money,

        @Schema(
                description = "Current status of the payment.",
                implementation = PaymentStatus.class,
                example = "CAPTURED"
        )
        PaymentStatus status,

        @Schema(
                description = "Payment method used for the transaction.",
                implementation = PaymentMethod.class,
                example = "CARD"
        )
        PaymentMethod method,

        @Schema(
                description = "Non-sensitive payment method metadata.",
                nullable = true
        )
        Map<String, Object> methodData,

        @Schema(
                description = "Last four digits of the card number, if applicable.",
                example = "4242",
                nullable = true
        )
        String cardLastFour,

        @Schema(
                description = "Card network or brand, if applicable.",
                example = "VISA",
                nullable = true
        )
        String cardBrand,

        @Schema(
                description = "Bank-provided transaction reference, if available.",
                example = "BANKREF123456",
                nullable = true
        )
        String bankReference,

        @Schema(
                description = "Error code when payment processing fails.",
                example = "PAYMENT_FAILED",
                nullable = true
        )
        String errorCode,

        @Schema(
                description = "Description of the payment failure, if applicable.",
                example = "Payment authorization failed.",
                nullable = true
        )
        String errorDescription,

        @Schema(
                description = "Total refunded amount in paise.",
                example = "50000",
                nullable = true
        )
        Long refundAmountPaise,

        @Schema(
                description = "Timestamp when the payment was captured.",
                example = "2026-12-21T10:30:00Z",
                nullable = true
        )
        Instant capturedAt,

        @Schema(
                description = "Timestamp when the payment was created.",
                example = "2026-12-21T10:00:00Z"
        )
        Instant createdAt

) {
}
