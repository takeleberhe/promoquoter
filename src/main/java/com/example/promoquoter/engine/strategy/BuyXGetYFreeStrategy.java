package com.example.promoquoter.engine.strategy;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.domain.enums.PromotionType;
import com.example.promoquoter.engine.CartContext;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Component
@NoArgsConstructor
public class BuyXGetYFreeStrategy implements PromotionStrategy {

    private UUID targetProductId;
    private int buyQty;
    private int freeQty;

    private BuyXGetYFreeStrategy(UUID targetProductId, int buyQty, int freeQty) {
        this.targetProductId = targetProductId;
        this.buyQty = buyQty;
        this.freeQty = freeQty;
    }

    @Override
    public boolean supports(PromotionType type) {
        return PromotionType.BUY_X_GET_Y == type;
    }

    @Override
    public PromotionStrategy init(Promotion promotion) {
        return new BuyXGetYFreeStrategy(
                promotion.getTargetProductId(),
                promotion.getBuyQuantity(),
                promotion.getGetFreeQuantity()
        );
    }

    @Override
    public void apply(CartContext context) {
        if (buyQty <= 0 || freeQty <= 0) return;

        for (CartContext.CartItemContext item : context.getItems()) {
            if (item.getProduct().getId().equals(targetProductId)) {
                int totalPurchased = item.getQuantity();
                int setSize = buyQty + freeQty;
                int completeSets = totalPurchased / setSize;
                int freeItemCount = completeSets * freeQty;

                if (freeItemCount > 0) {
                    BigDecimal unitPrice = item.getOriginalUnitPrice();
                    BigDecimal discount = unitPrice.multiply(BigDecimal.valueOf(freeItemCount)).setScale(2, RoundingMode.HALF_UP);

                    item.applyDiscount(discount);
                    context.addAuditLog(String.format("Applied Buy %d Get %d Free on Product [%s] (Free Items: %d)",
                            buyQty, freeQty, item.getProduct().getName(), freeItemCount));
                }
            }
        }
    }
}