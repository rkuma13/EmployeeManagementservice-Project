package com.pharmacypro.dto;

import java.math.BigDecimal;

public record TopMedicineResponse(Long medicineId, String medicineName, int quantitySold, BigDecimal revenue) {}
