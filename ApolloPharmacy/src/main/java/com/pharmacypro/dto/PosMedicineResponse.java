package com.pharmacypro.dto;

import java.math.BigDecimal;

public record PosMedicineResponse(Long id, String name, String barcode, String category,
                                  BigDecimal sellingPrice, BigDecimal gstPercentage,
                                  Integer availableQuantity) {}
