package com.example.purchaseconversionservice.external.persistence;

import com.example.purchaseconversionservice.domain.model.Purchase;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "purchases")
@Getter
@Setter
public class PurchaseEntity {
    @Id
    private UUID id;
    private String description;
    private LocalDate transactionDate;
    private BigDecimal amountUsd;

    public static PurchaseEntity fromDomain(Purchase purchase) {
        PurchaseEntity entity = new PurchaseEntity();
        entity.id = purchase.getId();
        entity.description = purchase.getDescription();
        entity.transactionDate = purchase.getTransactionDate();
        entity.amountUsd = purchase.getAmountUsd();
        return entity;
    }
}
