package com.example.payment.service;

import com.example.payment.dto.PaymentResponse;

/**
 * Tells the controller whether a new payment was created (201) or an
 * earlier request with the same Idempotency-Key was replayed (200).
 */
public record PaymentCreationResult(PaymentResponse payment, boolean created) {
}
