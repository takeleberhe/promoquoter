package com.example.promoquoter.service.impl;

import com.example.promoquoter.domain.entity.ConfirmedOrder;
import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.domain.enums.CustomerSegment;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.dto.request.CartItemRequest;
import com.example.promoquoter.dto.request.CartQuoteRequest;
import com.example.promoquoter.dto.response.CartConfirmResponse;
import com.example.promoquoter.dto.response.CartQuoteResponse;
import com.example.promoquoter.engine.CartContext;
import com.example.promoquoter.engine.pipeline.PromotionPipeline;
import com.example.promoquoter.exception.InsufficientStockException;
import com.example.promoquoter.exception.ResourceNotFoundException;
import com.example.promoquoter.repository.OrderRepository;
import com.example.promoquoter.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartPricingServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PromotionPipeline promotionPipeline;

    @InjectMocks
    private CartPricingServiceImpl cartPricingService;

    private Product product;
    private UUID productId;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        product = new Product();
        product.setId(productId);
        product.setName("Sample Product");
        product.setCategory(ProductCategory.GENERAL);
        product.setPrice(BigDecimal.valueOf(100.00));
        product.setStock(10);
    }

    @Test
    void shouldCreateQuoteWithSimplePricing() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        CartContext.CartItemContext itemContext = new CartContext.CartItemContext(product, 2);
        CartContext context = new CartContext(CustomerSegment.REGULAR, List.of(itemContext));
        when(promotionPipeline.execute(any(CartContext.class))).thenReturn(context);

        CartQuoteRequest request = new CartQuoteRequest(List.of(new CartItemRequest(productId, 2)), CustomerSegment.REGULAR);

        CartQuoteResponse response = cartPricingService.calculateQuote(request);

        assertThat(response).isNotNull();
        assertThat(response.itemBreakdown()).hasSize(1);
        assertThat(response.itemBreakdown().get(0).productName()).isEqualTo("Sample Product");
        assertThat(response.itemBreakdown().get(0).originalSubtotal()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(response.finalPrice()).isEqualByComparingTo(new BigDecimal("200.00"));
    }

    @Test
    void shouldThrowResourceNotFoundWhenProductDoesNotExistDuringQuote() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        CartQuoteRequest request = new CartQuoteRequest(List.of(new CartItemRequest(productId, 1)), CustomerSegment.REGULAR);

        assertThatThrownBy(() -> cartPricingService.calculateQuote(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found with ID: " + productId);
    }

    @Test
    void shouldThrowInsufficientStockWhenConfirmingCart() {
        product.setStock(1);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        CartQuoteRequest request = new CartQuoteRequest(List.of(new CartItemRequest(productId, 2)), CustomerSegment.REGULAR);

        assertThatThrownBy(() -> cartPricingService.confirmCart(request, null))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    void shouldConfirmCartAndSaveOrderWhenStockAvailable() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(orderRepository.save(any(ConfirmedOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartContext.CartItemContext itemContext = new CartContext.CartItemContext(product, 2);
        CartContext context = new CartContext(CustomerSegment.REGULAR, List.of(itemContext));
        when(promotionPipeline.execute(any(CartContext.class))).thenReturn(context);

        CartQuoteRequest request = new CartQuoteRequest(List.of(new CartItemRequest(productId, 2)), CustomerSegment.REGULAR);

        CartConfirmResponse response = cartPricingService.confirmCart(request, null);

        assertThat(response).isNotNull();
        assertThat(response.finalPrice()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(response.itemBreakdown()).hasSize(1);
    }

    @Test
    void shouldReturnExistingOrderWhenIdempotencyKeyMatchesAndTotalMatches() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(orderRepository.findByIdempotencyKey(eq("idem-key")))
                .thenReturn(Optional.of(new ConfirmedOrder(UUID.fromString("00000000-0000-0000-0000-000000000001"), "idem-key", BigDecimal.valueOf(200.00))));

        CartContext.CartItemContext itemContext = new CartContext.CartItemContext(product, 2);
        CartContext context = new CartContext(CustomerSegment.REGULAR, List.of(itemContext));
        when(promotionPipeline.execute(any(CartContext.class))).thenReturn(context);

        CartQuoteRequest request = new CartQuoteRequest(List.of(new CartItemRequest(productId, 2)), CustomerSegment.REGULAR);

        CartConfirmResponse response = cartPricingService.confirmCart(request, "idem-key");

        assertThat(response).isNotNull();
        assertThat(response.orderId()).isEqualTo("00000000-0000-0000-0000-000000000001");
        assertThat(response.finalPrice()).isEqualByComparingTo(new BigDecimal("200.00"));
    }
}
