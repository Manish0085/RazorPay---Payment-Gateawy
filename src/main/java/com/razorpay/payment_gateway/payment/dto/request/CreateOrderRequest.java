package com.razorpay.payment_gateway.payment.dto.request;

import com.razorpay.payment_gateway.common.entity.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.Map;

public record CreateOrderRequest(
        @NotNull(message = "Amount is required")
        Money money,

        @Size(max = 100)
        String receipt, // order-id (known to merchant)
        Map<String, Object> notes,
        Instant expiresAt,

        @Valid
        CustomerDetails customer
) {

        public record CustomerDetails(

                @Size(max = 200)
                String name,

                @Email
                @Size(max = 50)
                String email,

                @Size(max = 12)
                String phone
        ) {

        }
}
