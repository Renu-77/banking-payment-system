package com.example.payment.exception;

/**
 * The payment is not in a state that allows the requested action (maps to 409).
 */
public class InvalidPaymentStateException extends RuntimeException {

    public InvalidPaymentStateException(String message) {
        super(message);
    }
}
