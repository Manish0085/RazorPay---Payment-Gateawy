
package com.razorpay.payment_gateway.payment.gateway.dto;

import com.razorpay.payment_gateway.common.entity.Money;
import com.razorpay.payment_gateway.common.enums.PaymentMethod;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;
import java.util.UUID;

@Schema(
        name = "GatewayPaymentRequest",
        description = "Internal request containing payment information sent to a payment gateway."
)
public record PaymentRequest(

        @Schema(
                description = "Unique identifier of the payment.",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID paymentId,

        @Schema(
                description = "Unique identifier of the associated order.",
                example = "550e8400-e29b-41d4-a716-446655440001"
        )
        UUID orderId,

        @Schema(
                description = "Unique identifier of the merchant initiating the payment.",
                example = "550e8400-e29b-41d4-a716-446655440002"
        )
        UUID merchantId,

        @Schema(
                description = "Payment amount and currency information."
        )
        Money amount,

        @Schema(
                description = "Payment method selected for the transaction.",
                implementation = PaymentMethod.class,
                example = "UPI"
        )
        PaymentMethod method,

        @Schema(
                description = "Payment-method-specific details required by the gateway.",
                nullable = true
        )
        Map<String, Object> methodDetails

) {
}
