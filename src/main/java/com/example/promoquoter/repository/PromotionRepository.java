package com.example.promoquoter.repository;

import com.example.promoquoter.domain.entity.Promotion;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, UUID> {

    /**
     * Used by the Rule Engine to fetch active rules sorted by priority.
     */
    List<Promotion> findAllByOrderByPriorityOrderAsc();

    /**
     * Duplicate check for category-level promotions.
     */
    boolean existsByTypeAndTargetCategory(PromotionType type, ProductCategory targetCategory);

    /**
     * Duplicate check for product-specific promotions.
     */
    boolean existsByTypeAndTargetProductId(PromotionType type, UUID targetProductId);
}