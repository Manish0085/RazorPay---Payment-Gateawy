
package com.razorpay.payment_gateway.merchant.dto.response;

import com.razorpay.payment_gateway.common.enums.Environment;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(
        name = "ApiKeyResponse",
        description = "Response containing merchant API key metadata."
)
public record ApiKeyResponse(

        @Schema(
                description = "Unique identifier of the API key.",
                example = "550e8400-e29b-41d4-a716-446655440000",
                accessMode = Schema.AccessMode.READ_ONLY
        )
        UUID id,

        @Schema(
                description = "Public API key identifier.",
                example = "rzp_test_a8Kp2mN7xQ9vL3wB"
        )
        String keyId,

        @Schema(
                description = "Environment associated with the API key.",
                implementation = Environment.class,
                example = "TEST"
        )
        Environment environment,

        @Schema(
                description = "Indicates whether the API key is currently enabled.",
                example = "true"
        )
        boolean enabled,

        @Schema(
                description = "Timestamp when the API key was last used. Null if never used.",
                example = "2026-12-21T10:30:00Z",
                nullable = true
        )
        Instant lastUsedAt,

        @Schema(
                description = "Timestamp when the API key was created.",
                example = "2026-12-21T09:00:00Z"
        )
        Instant createdAt

) {
}
