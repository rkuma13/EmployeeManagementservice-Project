package com.pharmacypro.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MedicineRequest(
    @NotBlank @Size(max=150) String name,
    @NotBlank @Size(max=80) String barcode,
    @NotBlank @Size(max=80) String category,
    @NotBlank @Size(max=80) String batchNumber,
    @NotNull @Future LocalDate expiryDate,
    @NotNull @DecimalMin("0.01") BigDecimal purchasePrice,
    @NotNull @DecimalMin("0.01") BigDecimal sellingPrice,
    @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal gstPercentage,
    @NotNull @Min(0) Integer quantity,
    @NotNull @Min(0) Integer minimumStockLevel
) {}
