package com.pharmacypro.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseItemRequest(
    @NotNull Long medicineId,
    @NotBlank @Size(max=80) String batchNumber,
    @NotNull @Future LocalDate expiryDate,
    @NotNull @Min(1) Integer quantity,
    @NotNull @DecimalMin("0.01") BigDecimal purchasePrice
) {}
