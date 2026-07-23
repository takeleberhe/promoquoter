package com.example.promoquoter.engine.factory;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.engine.strategy.PromotionStrategy;
import com.example.promoquoter.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromotionRuleFactory {

    private final List<PromotionStrategy> strategies;

    // Spring automatically injects every PromotionStrategy bean found in the application context
    public PromotionRuleFactory(List<PromotionStrategy> strategies) {
        this.strategies = strategies;
    }

    public PromotionStrategy createStrategy(Promotion promotion) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(promotion.getType()))
                .findFirst()
                .map(strategy -> strategy.init(promotion))
                .orElseThrow(() -> new ResourceNotFoundException("No strategy implementation found for type: " + promotion.getType()));
    }
}