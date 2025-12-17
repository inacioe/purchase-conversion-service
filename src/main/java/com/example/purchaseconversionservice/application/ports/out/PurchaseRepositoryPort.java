package com.example.purchaseconversionservice.application.ports.out;

import com.example.purchaseconversionservice.domain.model.Purchase;

public interface PurchaseRepositoryPort {
    void save(Purchase purchase);
}
