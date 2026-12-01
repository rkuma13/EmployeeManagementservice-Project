package com.pharmacypro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseItemResponse(Long id, Long medicineId, String medicineName,
                                   String batchNumber, LocalDate expiryDate, Integer quantity,
                                   BigDecimal purchasePrice, BigDecimal gstPercentage,
                                   BigDecimal subtotal, BigDecimal gstAmount, BigDecimal totalAmount) {}
