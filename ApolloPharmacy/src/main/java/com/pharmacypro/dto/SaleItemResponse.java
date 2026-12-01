package com.pharmacypro.dto;

import java.math.BigDecimal;

public record SaleItemResponse(Long id, Long medicineId, Long medicineBatchId,
                               String medicineName, String batchNumber, Integer quantity,
                               BigDecimal unitPrice, BigDecimal discount,
                               BigDecimal gstPercentage, BigDecimal gstAmount,
                               BigDecimal lineTotal) {}
