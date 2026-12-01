package com.pharmacypro.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailySalesPointResponse(LocalDate date, long invoiceCount, BigDecimal revenue) {}
