package com.example.promoquoter.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "confirmed_orders", indexes = {
        @Index(name = "idx_idempotency_key", columnList = "idempotencyKey", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfirmedOrder {

    @Id
    private UUID orderId;

    private String idempotencyKey;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Builder.Default
    private Instant createdAt = Instant.now();

    public ConfirmedOrder(UUID orderId, String idempotencyKey, BigDecimal totalPrice) {
        this.orderId = orderId;
        this.idempotencyKey = idempotencyKey;
        this.totalPrice = totalPrice;
    }
}
