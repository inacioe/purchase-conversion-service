package com.example.purchaseconversionservice.external.controllers;

import com.example.purchaseconversionservice.application.commands.ConvertPurchaseCommand;
import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.dto.ConvertedPurchaseResponse;
import com.example.purchaseconversionservice.application.ports.in.PurchasePort;
import com.example.purchaseconversionservice.external.controllers.dto.PurchaseRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/purchases")
public class PurchaseController {
    private final PurchasePort purchasePort;

    public PurchaseController(PurchasePort purchasePort) {
        this.purchasePort = purchasePort;
    }

    @PostMapping
    public ResponseEntity<String> create(@Valid @RequestBody PurchaseRequest request) {
        String purchaseId = String.valueOf(UUID.randomUUID());
        purchasePort.create(CreatePurchaseCommand.builder()
                .purchaseId(purchaseId)
                .description(request.getDescription())
                .transactionDate(request.getTransactionDate())
                .amountUsd(request.getAmountUsd()).build());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(purchaseId);
    }

    @PostMapping("/{id}/convert")
    public ResponseEntity<ConvertedPurchaseResponse> convert(@PathVariable String id,
                                                             @RequestParam String targetCurrency) {
        ConvertedPurchaseResponse response = purchasePort.convert(ConvertPurchaseCommand.builder()
                .purchaseId(id)
                .targetCurrency(targetCurrency)
                .build());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
