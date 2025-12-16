package com.example.purchaseconversionservice.application.ports;

import com.example.purchaseconversionservice.application.ports.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.domain.model.Currency;
import com.example.purchaseconversionservice.domain.model.Purchase;

public interface PurchasePort {

    Purchase create(CreatePurchaseCommand command);
    Purchase convert(String id, Currency targetCurrency);
}
