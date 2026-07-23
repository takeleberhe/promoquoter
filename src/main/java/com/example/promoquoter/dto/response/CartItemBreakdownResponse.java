package com.example.promoquoter.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemBreakdownResponse(
        UUID productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal originalSubtotal,
        BigDecimal totalDiscount,
        BigDecimal finalLinePrice
) {}
