package com.pharmacypro.dto;

import java.time.LocalDate;

public record PosMedicineBatchResponse(Long id, String batchNumber, LocalDate expiryDate,
                                       Integer availableQuantity) {}
