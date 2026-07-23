package com.example.promoquoter.dto.request;

import com.example.promoquoter.domain.enums.CustomerSegment;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CartQuoteRequest(
        @NotEmpty(message = "Cart items cannot be empty")
        @Valid
        List<CartItemRequest> items,

        @NotNull(message = "Customer segment is required")
        CustomerSegment customerSegment
) {}