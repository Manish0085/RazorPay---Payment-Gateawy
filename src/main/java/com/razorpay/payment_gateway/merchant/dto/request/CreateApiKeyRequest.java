
package com.razorpay.payment_gateway.merchant.dto.request;

import com.razorpay.payment_gateway.common.enums.Environment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(
        name = "CreateApiKeyRequest",
        description = "Request payload for generating a merchant API key."
)
public record CreateApiKeyRequest(

        @NotNull(message = "Environment is required.")
        @Schema(
                description = "Environment in which the API key will be used.",
                example = "TEST",
                requiredMode = Schema.RequiredMode.REQUIRED,
                implementation = Environment.class
        )
        Environment environment

) {
}
