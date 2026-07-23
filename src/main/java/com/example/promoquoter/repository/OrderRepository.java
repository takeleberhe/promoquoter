package com.example.promoquoter.repository;

import com.example.promoquoter.domain.entity.ConfirmedOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<ConfirmedOrder, UUID> {
    Optional<ConfirmedOrder> findByIdempotencyKey(String idempotencyKey);
}