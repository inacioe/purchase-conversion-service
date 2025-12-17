package com.example.purchaseconversionservice.external.persistence;

import com.example.purchaseconversionservice.application.ports.out.PurchaseRepositoryPort;
import com.example.purchaseconversionservice.domain.model.Purchase;
import org.springframework.stereotype.Repository;

@Repository
public class JpaPurchaseRepository implements PurchaseRepositoryPort {

    private final SpringDataPurchaseRepository repository;

    public JpaPurchaseRepository(SpringDataPurchaseRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(Purchase purchase) {
        PurchaseEntity entity = PurchaseEntity.fromDomain(purchase);
        repository.save(entity);
    }
}
