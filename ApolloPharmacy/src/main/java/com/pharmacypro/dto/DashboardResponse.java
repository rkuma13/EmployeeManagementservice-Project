package com.pharmacypro.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(long todaySales, BigDecimal todayRevenue, long invoiceCount,
                               BigDecimal averageInvoiceValue, BigDecimal monthlySales,
                               List<TopMedicineResponse> topSelling) {}
