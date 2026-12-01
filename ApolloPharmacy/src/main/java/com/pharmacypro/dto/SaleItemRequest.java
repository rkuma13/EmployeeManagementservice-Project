package com.pharmacypro.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SaleItemRequest(
    @NotNull Long medicineId,
    Long medicineBatchId,
    @NotNull @Min(1) Integer quantity,
    @DecimalMin("0") @NotNull BigDecimal discount
) {}

