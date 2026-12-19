package com.example.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Only the amount and description can change, and only while the payment is PENDING.
 * Accounts and currency are fixed once created.
 */
public record PaymentUpdateRequest(
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be at least 0.01")
        @Digits(integer = 12, fraction = 2, message = "amount allows at most 12 digits and 2 decimals")
        BigDecimal amount,

        @Size(max = 140, message = "description must be at most 140 characters")
        String description
) {
}
