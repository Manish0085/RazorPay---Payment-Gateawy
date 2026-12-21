
package com.razorpay.payment_gateway.merchant.controller;

import com.razorpay.payment_gateway.merchant.dto.request.LoginRequest;
import com.razorpay.payment_gateway.merchant.dto.request.MerchantSignupRequest;
import com.razorpay.payment_gateway.merchant.dto.response.LoginResponse;
import com.razorpay.payment_gateway.merchant.dto.response.MerchantResponse;
import com.razorpay.payment_gateway.merchant.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequestMapping("/v1/auth")
@Tag(
        name = "Merchant Authentication",
        description = "APIs for merchant registration and authentication."
)
public class AuthController {

    AuthService authService;


    @PostMapping("/signup")
    @Operation(
            summary = "Register a new merchant",
            description = "Creates a new merchant account using the provided registration details."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Merchant registered successfully."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or validation failure."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Merchant already exists."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error."
            )
    })
    public ResponseEntity<MerchantResponse> signup(
            @Parameter(description = "Merchant registration information", required = true)
            @Valid @RequestBody MerchantSignupRequest request
    ) {
        MerchantResponse response = authService.signup(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }


    @PostMapping("/login")
    @Operation(
            summary = "Merchant login",
            description = "Authenticates a merchant using their registered credentials."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Merchant authenticated successfully."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or validation failure."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid merchant credentials."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Merchant account is not permitted to log in."
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error."
            )
    })
    public ResponseEntity<LoginResponse> login(
            @Parameter(description = "Merchant login credentials", required = true)
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response = authService.login(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}
