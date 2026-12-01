package com.pharmacypro.dto;

import jakarta.validation.constraints.*;

public record SupplierRequest(
    @NotBlank @Size(max=150) String name,
    @Size(max=150) String contactPerson,
    @NotBlank @Size(max=30) String phone,
    @Email @Size(max=150) String email,
    @Size(max=500) String address,
    @Size(max=30) String gstin,
    boolean active
) {}
