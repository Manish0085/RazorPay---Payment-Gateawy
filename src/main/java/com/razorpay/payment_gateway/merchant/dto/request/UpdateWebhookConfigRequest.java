package com.razorpay.payment_gateway.merchant.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;


@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateWebhookConfigRequest {


    @NotBlank(message = "Webhook URL is required")
    @Size(max = 500)
    @Pattern(regexp = "^http?://.+", message = "Webhook URL must be a valid http(s) URL")
    String targetUrl;

    @Size(max = 1000)
    String eventTypes;
}
