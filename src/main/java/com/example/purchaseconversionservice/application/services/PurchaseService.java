package com.example.purchaseconversionservice.application.services;

import com.example.purchaseconversionservice.application.commands.ConvertPurchaseCommand;
import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.dto.ConvertedPurchaseResponse;
import com.example.purchaseconversionservice.application.ports.in.PurchasePort;
import com.example.purchaseconversionservice.application.ports.out.PurchaseRepositoryPort;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseAmountException;
import com.example.purchaseconversionservice.domain.exceptions.InvalidPurchaseDateException;
import com.example.purchaseconversionservice.domain.model.Purchase;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class PurchaseService implements PurchasePort {

    private final PurchaseRepositoryPort repository;
    public PurchaseService(PurchaseRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public void create(CreatePurchaseCommand command) {
        validate(command);
        Purchase purchase = new Purchase(
                command.purchaseId(),
                command.description(),
                command.transactionDate(),
                command.amountUsd()
        );
        repository.save(purchase);
    }

    @Override
    public ConvertedPurchaseResponse convert(ConvertPurchaseCommand command) {
        // retrieve purchase by id
        // perform currency conversion
        // return updated purchase
        return ConvertedPurchaseResponse.builder().build();
    }

    private void validate(CreatePurchaseCommand command) {
        if (command.transactionDate().isAfter(LocalDate.now())) {
            throw new InvalidPurchaseDateException("Transaction date cannot be in the future.");
        }
        if (command.amountUsd().signum() <= 0) {
            throw new InvalidPurchaseAmountException("Amount must be greater than zero.");
        }
    }
}
