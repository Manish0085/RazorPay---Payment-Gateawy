
package com.razorpay.payment_gateway.vault.dto.response;

import com.razorpay.payment_gateway.common.enums.CardBrand;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing tokenized payment card details")
public record TokenizeResponse(

        @Schema(
                description = "Unique token representing the stored payment card",
                example = "tok_8f72a91bc34d"
        )
        String token,

        @Schema(
                description = "Last four digits of the card number",
                example = "4242"
        )
        String lastFour,

        @Schema(
                description = "Brand of the payment card",
                example = "VISA"
        )
        CardBrand cardBrand,

        @Schema(
                description = "Card expiration month",
                example = "12",
                minimum = "1",
                maximum = "12"
        )
        Integer expiryMonth,

        @Schema(
                description = "Card expiration year",
                example = "2029"
        )
        Integer expiryYear
) {
}
