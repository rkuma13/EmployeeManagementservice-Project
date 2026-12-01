package com.pharmacypro.dto;

public record SupplierResponse(Long id, String name, String contactPerson, String phone,
                               String email, String address, String gstin, boolean active) {}
