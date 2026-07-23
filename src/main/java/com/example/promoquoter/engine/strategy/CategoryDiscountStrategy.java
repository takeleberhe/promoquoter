package com.example.promoquoter.engine.strategy;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import com.example.promoquoter.engine.CartContext;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDiscountStrategy implements PromotionStrategy {

    private ProductCategory targetCategory;
    private BigDecimal discountPercentage;

    @Override
    public boolean supports(PromotionType type) {
        return PromotionType.PERCENT_OFF_CATEGORY == type;
    }

    @Override
    public PromotionStrategy init(Promotion promotion) {
        return new CategoryDiscountStrategy(
                promotion.getTargetCategory(),
                promotion.getPercentageDiscount()
        );
    }

    @Override
    public void apply(CartContext context) {
        BigDecimal factor = discountPercentage.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        boolean applied = false;

        for (CartContext.CartItemContext item : context.getItems()) {
            if (item.getProduct().getCategory() == targetCategory) {
                BigDecimal currentLineSubtotal = item.getFinalLinePrice();
                BigDecimal discount = currentLineSubtotal.multiply(factor).setScale(2, RoundingMode.HALF_UP);

                if (discount.compareTo(BigDecimal.ZERO) > 0) {
                    item.applyDiscount(discount);
                    applied = true;
                }
            }
        }

        if (applied) {
            context.addAuditLog(String.format("Applied %s%% off category [%s]", discountPercentage, targetCategory));
        }
    }
}