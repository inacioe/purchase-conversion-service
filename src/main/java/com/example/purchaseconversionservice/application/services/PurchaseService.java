package com.example.purchaseconversionservice.application.services;

import com.example.purchaseconversionservice.application.ports.PurchasePort;
import com.example.purchaseconversionservice.application.ports.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.domain.model.Currency;
import com.example.purchaseconversionservice.domain.model.Purchase;
import org.springframework.stereotype.Service;

@Service
public class PurchaseService implements PurchasePort {

    @Override
    public Purchase create(CreatePurchaseCommand command) {
        // validate business rules
        // create purchase entity
        // persist purchase entity
        return null;
    }

    @Override
    public Purchase convert(String id, Currency targetCurrency) {
        // retrieve purchase by id
        // perform currency conversion
        // return updated purchase
        return null;
    }
}
