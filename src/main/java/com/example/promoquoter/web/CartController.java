package com.example.promoquoter.web;

import com.example.promoquoter.dto.request.CartQuoteRequest;
import com.example.promoquoter.dto.response.CartConfirmResponse;
import com.example.promoquoter.dto.response.CartQuoteResponse;
import com.example.promoquoter.service.CartPricingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartPricingService cartPricingService;

    public CartController(CartPricingService cartPricingService) {
        this.cartPricingService = cartPricingService;
    }

    @PostMapping("/quote")
    public ResponseEntity<CartQuoteResponse> quote(@Valid @RequestBody CartQuoteRequest request) {
        CartQuoteResponse response = cartPricingService.calculateQuote(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm")
    public ResponseEntity<CartConfirmResponse> confirm(
            @Valid @RequestBody CartQuoteRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {

        CartConfirmResponse response = cartPricingService.confirmCart(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
