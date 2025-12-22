package com.example.purchaseconversionservice.external.controllers;

import com.example.purchaseconversionservice.application.exceptions.NoValidRateFoundException;
import com.example.purchaseconversionservice.application.exceptions.PurchaseNotFoundException;
import com.example.purchaseconversionservice.application.exceptions.UnsupportedCurrencyException;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseAmountException;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseDateException;
import com.example.purchaseconversionservice.external.controllers.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidPurchaseAmountException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAmount(
            InvalidPurchaseAmountException ex
    ) {
        return ResponseEntity
                .badRequest()
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(InvalidPurchaseDateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDate(
            InvalidPurchaseDateException ex
    ) {
        return ResponseEntity
                .badRequest()
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(UnsupportedCurrencyException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedCurrency(
            UnsupportedCurrencyException ex
    ) {
        return ResponseEntity
                .unprocessableEntity()
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(NoValidRateFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoValidRate(
            NoValidRateFoundException ex
    ) {
        return ResponseEntity
                .unprocessableEntity()
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(PurchaseNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePurchaseNotFound(PurchaseNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(ex.getMessage()));
    }
}

