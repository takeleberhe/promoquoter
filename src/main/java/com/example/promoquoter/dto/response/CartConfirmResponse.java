package com.example.promoquoter.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CartConfirmResponse(
        String orderId,
        BigDecimal finalPrice,
        List<CartItemBreakdownResponse> itemBreakdown
) {}