package com.example.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Incoming payload for creating a payment. The entity is never exposed directly.
 */
public record PaymentRequest(
        @NotBlank(message = "fromAccount is required")
        @Pattern(regexp = "\\d{10,12}", message = "fromAccount must be 10 to 12 digits")
        String fromAccount,

        @NotBlank(message = "toAccount is required")
        @Pattern(regexp = "\\d{10,12}", message = "toAccount must be 10 to 12 digits")
        String toAccount,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be at least 0.01")
        @Digits(integer = 12, fraction = 2, message = "amount allows at most 12 digits and 2 decimals")
        BigDecimal amount,

        @NotBlank(message = "currency is required")
        @Pattern(regexp = "[A-Z]{3}", message = "currency must be a 3-letter ISO code such as INR or USD")
        String currency,

        @Size(max = 140, message = "description must be at most 140 characters")
        String description
) {
}
