package com.pharmacypro.dto;

import com.pharmacypro.entity.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(Long id, String invoiceNumber, LocalDateTime saleDate,
                           Long customerId, BigDecimal subtotal, BigDecimal discountAmount,
                           BigDecimal gstAmount, BigDecimal totalAmount,
                           PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                           SaleStatus saleStatus, LocalDateTime cancelledAt,
                           String cancelReason, List<SaleItemResponse> items) {}
