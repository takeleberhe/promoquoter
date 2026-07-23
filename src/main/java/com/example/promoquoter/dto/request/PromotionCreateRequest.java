package com.example.promoquoter.dto.request;

import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record PromotionCreateRequest(
        @NotNull PromotionType type,
        ProductCategory targetCategory,
        BigDecimal percentageDiscount,
        UUID targetProductId,
        Integer buyQuantity,
        Integer getFreeQuantity,
        Integer priorityOrder
) {}
