package com.example.promoquoter.web;

import com.example.promoquoter.domain.entity.Promotion;
import java.util.UUID;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import com.example.promoquoter.dto.request.PromotionCreateRequest;
import com.example.promoquoter.service.PromotionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PromotionController.class)
class PromotionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PromotionService promotionService;

    @Test
    void shouldCreatePromotion() throws Exception {
        PromotionCreateRequest request = new PromotionCreateRequest(
                PromotionType.PERCENT_OFF_CATEGORY,
                ProductCategory.BOOKS,
                BigDecimal.valueOf(10),
                null,
                null,
                null,
                100
        );

        Promotion saved = new Promotion(UUID.fromString("00000000-0000-0000-0000-000000000004"), PromotionType.PERCENT_OFF_CATEGORY, ProductCategory.BOOKS,
                BigDecimal.valueOf(10), null, null, null, 100);
        when(promotionService.createPromotion(any(PromotionCreateRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/promotions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("00000000-0000-0000-0000-000000000004"))
                .andExpect(jsonPath("$.type").value("PERCENT_OFF_CATEGORY"))
                .andExpect(jsonPath("$.targetCategory").value("BOOKS"));
    }
}
