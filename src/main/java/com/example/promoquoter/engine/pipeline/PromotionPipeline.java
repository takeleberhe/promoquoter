package com.example.promoquoter.engine.pipeline;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.engine.CartContext;
import com.example.promoquoter.engine.factory.PromotionRuleFactory;
import com.example.promoquoter.engine.strategy.PromotionStrategy;
import com.example.promoquoter.repository.PromotionRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromotionPipeline {

    private final PromotionRepository promotionRepository;
    private final PromotionRuleFactory ruleFactory;

    public PromotionPipeline(PromotionRepository promotionRepository, PromotionRuleFactory ruleFactory) {
        this.promotionRepository = promotionRepository;
        this.ruleFactory = ruleFactory;
    }

    public CartContext execute(CartContext context) {
        // Fetch active promotions sorted by priority order
        List<Promotion> promotions = promotionRepository.findAllByOrderByPriorityOrderAsc();

        for (Promotion promo : promotions) {
            PromotionStrategy strategy = ruleFactory.createStrategy(promo);
            strategy.apply(context);
        }

        return context;
    }
}
