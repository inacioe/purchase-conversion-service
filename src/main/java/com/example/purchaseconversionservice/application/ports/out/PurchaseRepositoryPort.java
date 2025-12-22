package com.example.purchaseconversionservice.application.ports.out;

import com.example.purchaseconversionservice.domain.model.Purchase;

import java.util.Optional;

public interface PurchaseRepositoryPort {
    void save(Purchase purchase);
    Optional<Purchase> findById(String id);
}
