package com.example.purchaseconversionservice.application.ports;

import com.example.purchaseconversionservice.application.ports.commands.CreatePurchaseCommand;

import java.util.Currency;

public interface PurchasePort {

    void create(CreatePurchaseCommand command);
    void convert(String id, Currency targetCurrency);
}
