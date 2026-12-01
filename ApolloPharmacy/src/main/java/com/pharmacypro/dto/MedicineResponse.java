package com.pharmacypro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MedicineResponse(Long id, String name, String barcode, String category,
 String batchNumber, LocalDate expiryDate, BigDecimal purchasePrice,
 BigDecimal sellingPrice, BigDecimal gstPercentage, Integer quantity,
 Integer minimumStockLevel) {}
