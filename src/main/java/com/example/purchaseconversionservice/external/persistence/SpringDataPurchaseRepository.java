package com.example.purchaseconversionservice.external.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataPurchaseRepository
        extends JpaRepository<PurchaseEntity, UUID> {
}

