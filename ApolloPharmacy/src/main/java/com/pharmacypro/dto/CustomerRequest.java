package com.pharmacypro.dto;

import jakarta.validation.constraints.*;

public record CustomerRequest(@NotBlank @Size(max=150) String name,
                              @NotBlank @Size(max=30) String phone,
                              @Email @Size(max=150) String email,
                              @Size(max=500) String address) {}
