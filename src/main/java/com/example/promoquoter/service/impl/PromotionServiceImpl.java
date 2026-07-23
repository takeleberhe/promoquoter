package com.example.promoquoter.service.impl;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.dto.request.PromotionCreateRequest;
import com.example.promoquoter.exception.DuplicateResourceException;
import com.example.promoquoter.repository.PromotionRepository;
import com.example.promoquoter.service.PromotionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionServiceImpl implements PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionServiceImpl(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    @Override
    @Transactional
    public Promotion createPromotion(PromotionCreateRequest request) {
        // Prevent duplicate promotional rules for the same target category & type
        if (request.targetCategory() != null &&
                promotionRepository.existsByTypeAndTargetCategory(request.type(), request.targetCategory())) {
            throw new DuplicateResourceException(
                    "An active promotion of type '" + request.type() +
                            "' already exists for category '" + request.targetCategory() + "'."
            );
        }

        Promotion promotion = new Promotion();
        promotion.setType(request.type());
        promotion.setTargetCategory(request.targetCategory());
        promotion.setPercentageDiscount(request.percentageDiscount());
        promotion.setTargetProductId(request.targetProductId());
        promotion.setBuyQuantity(request.buyQuantity());
        promotion.setGetFreeQuantity(request.getFreeQuantity());
        promotion.setPriorityOrder(request.priorityOrder() != null ? request.priorityOrder() : 100);

        return promotionRepository.save(promotion);
    }
}