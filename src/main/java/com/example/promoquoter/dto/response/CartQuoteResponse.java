package com.example.promoquoter.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CartQuoteResponse(
        List<CartItemBreakdownResponse> itemBreakdown,
        BigDecimal subtotal,
        BigDecimal totalDiscount,
        BigDecimal finalPrice,
        List<String> appliedPromotions
) {}
