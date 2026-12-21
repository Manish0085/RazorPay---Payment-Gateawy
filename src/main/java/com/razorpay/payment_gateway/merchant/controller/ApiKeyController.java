
package com.razorpay.payment_gateway.merchant.controller;

import com.razorpay.payment_gateway.merchant.dto.request.CreateApiKeyRequest;
import com.razorpay.payment_gateway.merchant.dto.response.ApiKeyCreateResponse;
import com.razorpay.payment_gateway.merchant.dto.response.ApiKeyResponse;
import com.razorpay.payment_gateway.merchant.security.MerchantContext;
import com.razorpay.payment_gateway.merchant.service.ApiKeyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/v1/merchants/api-keys")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(
        name = "Merchant API Keys",
        description = "APIs for creating, listing, revoking, and rotating merchant API keys."
)
public class ApiKeyController {

    ApiKeyService apiKeyService;
    MerchantContext merchantContext;

    @PostMapping
    @Operation(
            summary = "Create API key",
            description = "Generates a new API key for the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "API key created successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid request data."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "409", description = "API key creation conflict."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<ApiKeyCreateResponse> create(
            @Valid @RequestBody CreateApiKeyRequest request
    ) {
        UUID merchantId = merchantContext.getMerchantId();

        log.info("API key creation initiated for merchantId={}", merchantId);

        ApiKeyCreateResponse response = apiKeyService.create(merchantId, request);

        log.info("API key created successfully for merchantId={}", merchantId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(
            summary = "List API keys",
            description = "Retrieves all API keys associated with the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API keys retrieved successfully."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<List<ApiKeyResponse>> list() {

        UUID merchantId = merchantContext.getMerchantId();

        log.debug("Fetching API keys for merchantId={}", merchantId);

        List<ApiKeyResponse> apiKeys = apiKeyService.listByMerchant(merchantId);

        log.info("API keys retrieved successfully for merchantId={}, count={}",
                merchantId, apiKeys.size());

        return ResponseEntity.ok(apiKeys);
    }

    @DeleteMapping("/{keyId}")
    @Operation(
            summary = "Revoke API key",
            description = "Revokes an API key belonging to the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "API key revoked successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid API key identifier."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "404", description = "API key not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<Void> revoke(
            @Parameter(
                    description = "Unique identifier of the API key to revoke.",
                    required = true
            )
            @PathVariable UUID keyId
    ) {

        UUID merchantId = merchantContext.getMerchantId();

        log.info("API key revocation initiated for merchantId={}, keyId={}",
                merchantId, keyId);

        apiKeyService.revoke(merchantId, keyId);

        log.info("API key revoked successfully for merchantId={}, keyId={}",
                merchantId, keyId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{keyId}/rotate")
    @Operation(
            summary = "Rotate API key",
            description = "Generates a new API key and rotates the existing key for the authenticated merchant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API key rotated successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid API key identifier."),
            @ApiResponse(responseCode = "401", description = "Merchant authentication required."),
            @ApiResponse(responseCode = "404", description = "API key not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<ApiKeyCreateResponse> rotateKey(
            @Parameter(
                    description = "Unique identifier of the API key to rotate.",
                    required = true
            )
            @PathVariable UUID keyId
    ) {

        UUID merchantId = merchantContext.getMerchantId();

        log.info("API key rotation initiated for merchantId={}, keyId={}",
                merchantId, keyId);

        ApiKeyCreateResponse response = apiKeyService.rotate(merchantId, keyId);

        log.info("API key rotated successfully for merchantId={}, keyId={}",
                merchantId, keyId);

        return ResponseEntity.ok(response);
    }
}
