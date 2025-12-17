package com.example.purchaseconversionservice.domain.exceptions;

public class InvalidPurchaseDateException extends RuntimeException {
    public InvalidPurchaseDateException(String message) {
        super(message);
    }
}
