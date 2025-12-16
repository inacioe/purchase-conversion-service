package com.example.purchaseconversionservice.external.controllers;

import com.example.purchaseconversionservice.application.ports.PurchasePort;
import com.example.purchaseconversionservice.application.ports.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.domain.model.Currency;
import com.example.purchaseconversionservice.external.controllers.dtos.PurchaseRequest;
import com.example.purchaseconversionservice.external.controllers.dtos.PurchaseResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/purchases")
public class PurchaseController {
    private final PurchasePort purchasePort;

    public PurchaseController(PurchasePort purchasePort) {
        this.purchasePort = purchasePort;
    }

    @PostMapping
    public ResponseEntity<PurchaseResponse> create(@RequestBody PurchaseRequest request) {
        purchasePort.create(new CreatePurchaseCommand(
                request.getDescription(),
                LocalDate.parse(request.getTransactionDate()),
                request.getAmountUsd()
        ));
        return ResponseEntity.ok(new PurchaseResponse());
    }


    @PostMapping
    public ResponseEntity<PurchaseResponse> convert(@RequestBody PurchaseRequest request) {
        purchasePort.convert(request.getDescription(), new Currency());
        return ResponseEntity.ok(new PurchaseResponse());
    }
}
