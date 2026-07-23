package com.example.promoquoter.domain.entity;

import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.domain.enums.PromotionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "promotions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PromotionType type;

    @Enumerated(EnumType.STRING)
    private ProductCategory targetCategory;

    @Column(precision = 5, scale = 2)
    private BigDecimal percentageDiscount;

    private UUID targetProductId;
    private Integer buyQuantity;
    private Integer getFreeQuantity;

    @Column(nullable = false)
    @Builder.Default
    private Integer priorityOrder = 100;
}

