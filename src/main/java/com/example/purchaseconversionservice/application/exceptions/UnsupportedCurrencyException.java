package com.example.purchaseconversionservice.application.exceptions;

public class UnsupportedCurrencyException extends RuntimeException {

    public UnsupportedCurrencyException(String currency) {
        super("Currency not supported: " + currency);
    }
}

