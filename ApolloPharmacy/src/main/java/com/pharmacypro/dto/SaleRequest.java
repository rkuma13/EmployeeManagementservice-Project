package com.pharmacypro.dto;

import com.pharmacypro.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record SaleRequest(
    Long customerId,
    @NotNull PaymentMethod paymentMethod,
    @DecimalMin("0") @NotNull BigDecimal discountAmount,
    @NotEmpty List<@Valid SaleItemRequest> items,
    String idempotencyKey
) {}
