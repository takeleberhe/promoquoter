package com.example.promoquoter.repository;

import com.example.promoquoter.domain.entity.ConfirmedOrder;
import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class RepositoryIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PromotionRepository promotionRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldFindProductByNameIgnoreCase() {
        Product product = new Product("Test Product", ProductCategory.GENERAL, BigDecimal.valueOf(42.50), 5);
        productRepository.saveAndFlush(product);

        assertThat(productRepository.findByNameIgnoreCase("test product")).isPresent()
                .get().matches(found -> found.getName().equals("Test Product"));
    }

    @Test
    void shouldDetectPromotionExistsByTypeAndTargetCategory() {
        Promotion promotion = new Promotion();
        promotion.setType(PromotionType.BUY_X_GET_Y);
        promotion.setTargetCategory(ProductCategory.CLOTHING);
        promotion.setPercentageDiscount(BigDecimal.valueOf(0));
        promotion.setPriorityOrder(50);
        promotionRepository.saveAndFlush(promotion);

        assertThat(promotionRepository.existsByTypeAndTargetCategory(PromotionType.BUY_X_GET_Y, ProductCategory.CLOTHING))
                .isTrue();
        assertThat(promotionRepository.existsByTypeAndTargetCategory(PromotionType.PERCENT_OFF_CATEGORY, ProductCategory.CLOTHING))
                .isFalse();
    }

    @Test
    void shouldDetectPromotionExistsByTypeAndTargetProductId() {
        UUID productId = UUID.randomUUID();
        Promotion promotion = new Promotion();
        promotion.setType(PromotionType.BUY_X_GET_Y);
        promotion.setTargetProductId(productId);
        promotion.setPriorityOrder(90);
        promotionRepository.saveAndFlush(promotion);

        assertThat(promotionRepository.existsByTypeAndTargetProductId(PromotionType.BUY_X_GET_Y, productId)).isTrue();
        assertThat(promotionRepository.existsByTypeAndTargetProductId(PromotionType.PERCENT_OFF_CATEGORY, productId)).isFalse();
    }

    @Test
    void shouldFindOrderByIdempotencyKey() {
        UUID orderId = UUID.randomUUID();
        ConfirmedOrder order = new ConfirmedOrder(orderId, "idem-001", BigDecimal.valueOf(50.00));
        orderRepository.saveAndFlush(order);

        assertThat(orderRepository.findByIdempotencyKey("idem-001")).isPresent()
                .get().extracting(ConfirmedOrder::getOrderId).isEqualTo(orderId);
    }
}
