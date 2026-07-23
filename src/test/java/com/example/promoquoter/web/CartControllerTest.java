package com.example.promoquoter.web;

import com.example.promoquoter.domain.enums.CustomerSegment;
import com.example.promoquoter.dto.request.CartItemRequest;
import com.example.promoquoter.dto.request.CartQuoteRequest;
import com.example.promoquoter.dto.response.CartConfirmResponse;
import com.example.promoquoter.dto.response.CartItemBreakdownResponse;
import com.example.promoquoter.dto.response.CartQuoteResponse;
import java.util.UUID;
import com.example.promoquoter.service.CartPricingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CartPricingService cartPricingService;

    @Test
    void shouldQuoteCart() throws Exception {
        UUID productId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        CartQuoteRequest request = new CartQuoteRequest(
                List.of(new CartItemRequest(productId, 2)),
                CustomerSegment.REGULAR
        );

        CartItemBreakdownResponse breakdown = new CartItemBreakdownResponse(
                productId,
                "Product A",
                2,
                BigDecimal.valueOf(50.00),
                BigDecimal.valueOf(100.00),
                BigDecimal.ZERO,
                BigDecimal.valueOf(100.00)
        );

        CartQuoteResponse response = new CartQuoteResponse(
                List.of(breakdown),
                BigDecimal.valueOf(100.00),
                BigDecimal.ZERO,
                BigDecimal.valueOf(100.00),
                List.of()
        );

        when(cartPricingService.calculateQuote(any(CartQuoteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/cart/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(100.00))
                .andExpect(jsonPath("$.itemBreakdown[0].productName").value("Product A"));
    }

    @Test
    void shouldConfirmCart() throws Exception {
        UUID productId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        CartQuoteRequest request = new CartQuoteRequest(
                List.of(new CartItemRequest(productId, 2)),
                CustomerSegment.REGULAR
        );

        CartItemBreakdownResponse breakdown = new CartItemBreakdownResponse(
                productId,
                "Product A",
                2,
                BigDecimal.valueOf(50.00),
                BigDecimal.valueOf(100.00),
                BigDecimal.ZERO,
                BigDecimal.valueOf(100.00)
        );

        CartConfirmResponse response = new CartConfirmResponse(
                "ORD-1234",
                BigDecimal.valueOf(100.00),
                List.of(breakdown)
        );

        when(cartPricingService.confirmCart(any(CartQuoteRequest.class), any(String.class))).thenReturn(response);

        mockMvc.perform(post("/cart/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", "idem-123")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value("ORD-1234"))
                .andExpect(jsonPath("$.finalPrice").value(100.00));
    }
}
