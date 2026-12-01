package com.pharmacypro.dto;

import java.math.BigDecimal;
import java.util.List;

public record MonthlySalesResponse(int year, int month, long invoiceCount,
                                   BigDecimal revenue, BigDecimal averageInvoiceValue,
                                   List<DailySalesPointResponse> dailySales,
                                   List<TopMedicineResponse> topMedicines) {}
