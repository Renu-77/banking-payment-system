package com.example.payment.exception;

/**
 * The request is well-formed but breaks a business rule (maps to 422).
 */
public class InvalidPaymentException extends RuntimeException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}
