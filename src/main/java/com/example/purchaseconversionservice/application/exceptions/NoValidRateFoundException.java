package com.example.purchaseconversionservice.application.exceptions;

public class NoValidRateFoundException extends RuntimeException {
    public NoValidRateFoundException(String message) {
        super(message);
    }
}
