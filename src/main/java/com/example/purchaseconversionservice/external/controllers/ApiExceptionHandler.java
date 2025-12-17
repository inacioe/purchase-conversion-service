package com.example.purchaseconversionservice.external.controllers;

import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseAmountException;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseDateException;
import com.example.purchaseconversionservice.external.controllers.dto.ErrorResponse;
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
}

