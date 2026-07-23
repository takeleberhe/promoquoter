package com.example.promoquoter.service;

import com.example.promoquoter.dto.request.CartQuoteRequest;
import com.example.promoquoter.dto.response.CartConfirmResponse;
import com.example.promoquoter.dto.response.CartQuoteResponse;

public interface CartPricingService {
    CartQuoteResponse calculateQuote(CartQuoteRequest request);

    CartConfirmResponse confirmCart(CartQuoteRequest request, String idempotencyKey);
}
