package com.example.purchaseconversionservice.application.services;

import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.dto.ConvertedPurchaseResponse;
import com.example.purchaseconversionservice.application.ports.in.PurchasePort;
import org.springframework.stereotype.Service;

@Service
public class PurchaseService implements PurchasePort {

    @Override
    public void create(CreatePurchaseCommand command) {
        // validate business rules
        // create purchase entity
        // persist purchase entity
    }

    @Override
    public ConvertedPurchaseResponse convert(String id, String targetCurrency) {
        // retrieve purchase by id
        // perform currency conversion
        // return updated purchase
        return ConvertedPurchaseResponse.builder().build();
    }
}
