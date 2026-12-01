package com.pharmacypro.dto;

import com.pharmacypro.entity.PurchaseStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PurchaseResponse(Long id, String invoiceNumber, SupplierResponse supplier,
                               PurchaseStatus status, LocalDate purchaseDate,
                               BigDecimal subtotal, BigDecimal gstAmount,
                               BigDecimal totalAmount, List<PurchaseItemResponse> items) {}
