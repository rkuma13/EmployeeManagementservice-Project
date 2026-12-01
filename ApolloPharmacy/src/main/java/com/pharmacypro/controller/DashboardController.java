package com.pharmacypro.controller;

import com.pharmacypro.dto.DashboardResponse;
import com.pharmacypro.service.SaleService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final SaleService sales;
    public DashboardController(SaleService sales){this.sales=sales;}

    @GetMapping
    public DashboardResponse get(){
        LocalDate now=LocalDate.now();
        var daily=sales.dailyReport(now);
        var monthly=sales.monthlyReport(now.getYear(),now.getMonthValue());
        return new DashboardResponse(daily.invoiceCount(),daily.revenue(),daily.invoiceCount(),daily.averageInvoiceValue(),monthly.revenue(),monthly.topMedicines());
    }
}
