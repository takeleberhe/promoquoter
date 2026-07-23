package com.example.promoquoter;

import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import com.example.promoquoter.dto.request.CartItemRequest;
import com.example.promoquoter.dto.request.CartQuoteRequest;
import com.example.promoquoter.dto.request.ProductCreateRequest;
import com.example.promoquoter.dto.request.PromotionCreateRequest;
import com.example.promoquoter.repository.ProductRepository;
import com.example.promoquoter.repository.PromotionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PromoquoterApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PromotionRepository promotionRepository;

    @Test
    void contextLoads() {
        assertThat(mockMvc).isNotNull();
        assertThat(productRepository).isNotNull();
        assertThat(promotionRepository).isNotNull();
    }

    @Test
    void shouldCreateProductThroughControllerAndPersistToDatabase() throws Exception {
        ProductCreateRequest request = new ProductCreateRequest(
                "Integration Product",
                ProductCategory.GENERAL,
                BigDecimal.valueOf(25.50),
                20
        );

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        Product saved = productRepository.findByNameIgnoreCase("Integration Product").orElseThrow();
        assertThat(saved.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(25.50));
        assertThat(saved.getStock()).isEqualTo(20);
    }

    @Test
    void shouldCreatePromotionAndPersistIt() throws Exception {
        PromotionCreateRequest request = new PromotionCreateRequest(
                PromotionType.PERCENT_OFF_CATEGORY,
                ProductCategory.BOOKS,
                BigDecimal.valueOf(10),
                null,
                null,
                null,
                100
        );

        mockMvc.perform(post("/promotions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("PERCENT_OFF_CATEGORY"))
                .andExpect(jsonPath("$.targetCategory").value("BOOKS"));

        assertThat(promotionRepository.findAll())
                .anyMatch(promotion -> promotion.getType() == PromotionType.PERCENT_OFF_CATEGORY
                        && promotion.getTargetCategory() == ProductCategory.BOOKS
                        && promotion.getPercentageDiscount().compareTo(BigDecimal.valueOf(10)) == 0);
    }

    @Test
    void shouldQuoteAndConfirmCartWithCategoryPromotion() throws Exception {
        // Create product
        ProductCreateRequest productRequest = new ProductCreateRequest(
                "Promo Product",
                ProductCategory.CLOTHING,
                BigDecimal.valueOf(50.00),
                10
        );

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isCreated());

        // Create category promotion
        PromotionCreateRequest promotionRequest = new PromotionCreateRequest(
                PromotionType.PERCENT_OFF_CATEGORY,
                ProductCategory.CLOTHING,
                BigDecimal.valueOf(20),
                null,
                null,
                null,
                100
        );

        mockMvc.perform(post("/promotions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promotionRequest)))
                .andExpect(status().isCreated());

        // Quote the cart
        CartQuoteRequest quoteRequest = new CartQuoteRequest(
                List.of(new CartItemRequest(productRepository.findByNameIgnoreCase("Promo Product").orElseThrow().getId(), 2)),
                ProductCategory.CLOTHING == ProductCategory.CLOTHING ? com.example.promoquoter.domain.enums.CustomerSegment.REGULAR : null
        );

        mockMvc.perform(post("/cart/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(quoteRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(100.00))
                .andExpect(jsonPath("$.finalPrice").value(80.00));

        // Confirm the cart
        mockMvc.perform(post("/cart/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", "promo-cart-123")
                        .content(objectMapper.writeValueAsString(quoteRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalPrice").value(80.00));

        Product saved = productRepository.findByNameIgnoreCase("Promo Product").orElseThrow();
        assertThat(saved.getStock()).isEqualTo(8);
    }
}
