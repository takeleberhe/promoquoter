package com.example.promoquoter.service;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.dto.request.PromotionCreateRequest;

public interface PromotionService {
    Promotion createPromotion(PromotionCreateRequest request);
}
