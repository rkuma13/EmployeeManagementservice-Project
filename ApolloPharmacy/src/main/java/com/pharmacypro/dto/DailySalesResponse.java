package com.pharmacypro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DailySalesResponse(LocalDate date, long invoiceCount, BigDecimal revenue,
                                 BigDecimal averageInvoiceValue, List<TopMedicineResponse> topMedicines) {}
