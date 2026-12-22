
package com.razorpay.payment_gateway.payment.dto.request;

import com.razorpay.payment_gateway.common.enums.PaymentMethod;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

@Schema(
        name = "PaymentInitRequest",
        description = "Request payload for initiating a payment against an existing order."
)
public record PaymentInitRequest(

        @NotNull(message = "Order ID is required.")
        @Schema(
                description = "Unique identifier of the order for which payment is initiated.",
                example = "550e8400-e29b-41d4-a716-446655440000",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        UUID orderId,

        @NotNull(message = "Payment method is required.")
        @Schema(
                description = "Payment method selected by the customer.",
                implementation = PaymentMethod.class,
                example = "UPI",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        PaymentMethod method,

        @Size(max = 20, message = "Method details cannot contain more than 20 entries.")
        @Schema(
                description = "Additional payment-method-specific details required to initiate the payment.",
                nullable = true
        )
        Map<String, Object> methodDetails

) {
}
