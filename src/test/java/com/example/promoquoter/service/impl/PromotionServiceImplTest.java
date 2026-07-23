package com.example.promoquoter.service.impl;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import com.example.promoquoter.dto.request.PromotionCreateRequest;
import com.example.promoquoter.exception.DuplicateResourceException;
import com.example.promoquoter.repository.PromotionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionServiceImplTest {

    @Mock
    private PromotionRepository promotionRepository;

    @InjectMocks
    private PromotionServiceImpl promotionService;

    @Test
    void shouldCreatePromotionWhenNoDuplicateExists() {
        PromotionCreateRequest request = new PromotionCreateRequest(
                PromotionType.PERCENT_OFF_CATEGORY,
                ProductCategory.ELECTRONICS,
                BigDecimal.valueOf(15),
                null,
                null,
                null,
                null
        );

        when(promotionRepository.existsByTypeAndTargetCategory(PromotionType.PERCENT_OFF_CATEGORY, ProductCategory.ELECTRONICS))
                .thenReturn(false);
        when(promotionRepository.save(any(Promotion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Promotion created = promotionService.createPromotion(request);

        assertThat(created).isNotNull();
        assertThat(created.getType()).isEqualTo(PromotionType.PERCENT_OFF_CATEGORY);
        assertThat(created.getTargetCategory()).isEqualTo(ProductCategory.ELECTRONICS);
        assertThat(created.getPercentageDiscount()).isEqualByComparingTo(BigDecimal.valueOf(15));
        assertThat(created.getPriorityOrder()).isEqualTo(100);
    }

    @Test
    void shouldThrowWhenDuplicatePromotionExistsForCategory() {
        PromotionCreateRequest request = new PromotionCreateRequest(
                PromotionType.PERCENT_OFF_CATEGORY,
                ProductCategory.BOOKS,
                BigDecimal.valueOf(20),
                null,
                null,
                null,
                null
        );

        when(promotionRepository.existsByTypeAndTargetCategory(PromotionType.PERCENT_OFF_CATEGORY, ProductCategory.BOOKS))
                .thenReturn(true);

        assertThatThrownBy(() -> promotionService.createPromotion(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists for category");
    }
}
