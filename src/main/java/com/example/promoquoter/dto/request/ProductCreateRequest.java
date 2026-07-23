package com.example.promoquoter.dto.request;

import com.example.promoquoter.domain.enums.ProductCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductCreateRequest(
        @NotBlank String name,
        @NotNull ProductCategory category,
        @DecimalMin("0.01") BigDecimal price,
        @Min(0) int stock
) {}
