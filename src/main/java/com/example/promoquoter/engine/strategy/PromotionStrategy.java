package com.example.promoquoter.engine.strategy;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.domain.enums.PromotionType;
import com.example.promoquoter.engine.CartContext;

public interface PromotionStrategy {
    /**
     * Identifies if this strategy handles the given promotion type.
     */
    boolean supports(PromotionType type);

    /**
     * Configures the strategy instance with persisted parameters from the promotion entity.
     */
    PromotionStrategy init(Promotion promotion);

    /**
     * Executes promotion discount logic against the evolving CartContext.
     */
    void apply(CartContext context);
}