package com.example.purchaseconversionservice.application.ports.in;

import com.example.purchaseconversionservice.application.commands.ConvertPurchaseCommand;
import com.example.purchaseconversionservice.application.commands.CreatePurchaseCommand;
import com.example.purchaseconversionservice.application.dto.ConvertedPurchaseResponse;

public interface PurchasePort {

    void create(CreatePurchaseCommand command);
    ConvertedPurchaseResponse convert(ConvertPurchaseCommand command);
}
