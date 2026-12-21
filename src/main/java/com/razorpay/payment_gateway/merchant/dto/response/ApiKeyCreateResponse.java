
package com.razorpay.payment_gateway.merchant.dto.response;

import com.razorpay.payment_gateway.common.enums.Environment;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(
        name = "ApiKeyCreateResponse",
        description = "Response containing newly generated API key details."
)
public record ApiKeyCreateResponse(

        @Schema(
                description = "Unique identifier of the API key.",
                example = "550e8400-e29b-41d4-a716-446655440000",
                accessMode = Schema.AccessMode.READ_ONLY
        )
        UUID id,

        @Schema(
                description = "Public API key identifier used for authentication.",
                example = "rzp_test_abc123xyz"
        )
        String keyId,

        @Schema(
                description = "Secret associated with the API key. Returned only once during key creation.",
                example = "secret_abc123xyz",
                accessMode = Schema.AccessMode.READ_ONLY
        )
        String keySecret,

        @Schema(
                description = "Environment for which the API key was generated.",
                implementation = Environment.class,
                example = "TEST"
        )
        Environment environment

) {
}
