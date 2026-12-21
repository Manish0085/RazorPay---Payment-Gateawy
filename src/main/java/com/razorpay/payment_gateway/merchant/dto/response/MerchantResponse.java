
package com.razorpay.payment_gateway.merchant.dto.response;

import com.razorpay.payment_gateway.common.enums.BusinessType;
import com.razorpay.payment_gateway.common.enums.MerchantStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Represents the merchant details returned by the payment gateway API.
 *
 * @param id             unique identifier of the merchant
 * @param name           merchant's registered contact name
 * @param email          merchant's registered email address
 * @param businessName   registered business name
 * @param businessType   category or type of the merchant's business
 * @param merchantStatus current account status of the merchant
 */
@Schema(
        name = "MerchantResponse",
        description = "Response containing merchant profile and account information."
)
public record MerchantResponse(

        @Schema(
                description = "Unique identifier of the merchant.",
                example = "550e8400-e29b-41d4-a716-446655440000",
                accessMode = Schema.AccessMode.READ_ONLY
        )
        UUID id,

        @Schema(
                description = "Registered name of the merchant.",
                example = "Manish Kumar"
        )
        String name,

        @Schema(
                description = "Registered email address of the merchant.",
                example = "merchant@example.com"
        )
        String email,

        @Schema(
                description = "Official registered business name.",
                example = "ABC Technologies Pvt Ltd"
        )
        String businessName,

        @Schema(
                description = "Type of business operated by the merchant.",
                implementation = BusinessType.class
        )
        BusinessType businessType,

        @Schema(
                description = "Current status of the merchant account.",
                implementation = MerchantStatus.class
        )
        MerchantStatus merchantStatus

) {
}