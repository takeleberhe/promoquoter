package com.example.promoquoter.service.impl;

import com.example.promoquoter.domain.entity.ConfirmedOrder;
import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.dto.request.CartItemRequest;
import com.example.promoquoter.dto.request.CartQuoteRequest;
import com.example.promoquoter.dto.response.CartConfirmResponse;
import com.example.promoquoter.dto.response.CartItemBreakdownResponse;
import com.example.promoquoter.dto.response.CartQuoteResponse;
import com.example.promoquoter.engine.CartContext;
import com.example.promoquoter.engine.pipeline.PromotionPipeline;
import com.example.promoquoter.exception.InsufficientStockException;
import com.example.promoquoter.exception.ResourceNotFoundException;
import com.example.promoquoter.repository.OrderRepository;
import com.example.promoquoter.repository.ProductRepository;
import com.example.promoquoter.service.CartPricingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CartPricingServiceImpl implements CartPricingService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PromotionPipeline promotionPipeline;

    public CartPricingServiceImpl(ProductRepository productRepository,
                                  OrderRepository orderRepository,
                                  PromotionPipeline promotionPipeline) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.promotionPipeline = promotionPipeline;
    }

    @Override
    @Transactional(readOnly = true)
    public CartQuoteResponse calculateQuote(CartQuoteRequest request) {
        CartContext context = buildAndExecuteContext(request);
        return mapToQuoteResponse(context);
    }

    @Override
    @Transactional
    public CartConfirmResponse confirmCart(CartQuoteRequest request, String idempotencyKey) {

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<ConfirmedOrder> existingOrder = orderRepository.findByIdempotencyKey(idempotencyKey);
            if (existingOrder.isPresent()) {
                ConfirmedOrder order = existingOrder.get();

                // Optional: Ensure the price matches the recorded order total
                CartContext context = buildAndExecuteContext(request);
                if (context.calculateGrandTotal().compareTo(order.getTotalPrice()) != 0) {
                    throw new IllegalArgumentException("Idempotency key reused with mismatched request payload.");
                }

                return new CartConfirmResponse(order.getOrderId().toString(), order.getTotalPrice(), mapToBreakdown(context));
            }
        }
        for (CartItemRequest itemReq : request.items()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemReq.productId()));

            if (product.getStock() < itemReq.qty()) {
                throw new InsufficientStockException(
                        String.format("Insufficient stock for product [%s]. Requested: %d, Available: %d",
                                product.getName(), itemReq.qty(), product.getStock())
                );
            }

            product.setStock(product.getStock() - itemReq.qty());
            productRepository.save(product);
        }

        CartContext context = buildAndExecuteContext(request);
        BigDecimal finalPrice = context.calculateGrandTotal();

        UUID orderId = UUID.randomUUID();
        ConfirmedOrder order = new ConfirmedOrder(orderId, idempotencyKey, finalPrice);
        orderRepository.save(order);

        return new CartConfirmResponse(orderId.toString(), finalPrice, mapToBreakdown(context));
    }

    private CartContext buildAndExecuteContext(CartQuoteRequest request) {
        List<CartContext.CartItemContext> itemContexts = new ArrayList<>();

        for (CartItemRequest itemReq : request.items()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + itemReq.productId()));
            itemContexts.add(new CartContext.CartItemContext(product, itemReq.qty()));
        }

        CartContext context = new CartContext(request.customerSegment(), itemContexts);
        return promotionPipeline.execute(context);
    }

    private CartQuoteResponse mapToQuoteResponse(CartContext context) {
        List<CartItemBreakdownResponse> breakdowns = mapToBreakdown(context);

        BigDecimal subtotal = breakdowns.stream()
                .map(CartItemBreakdownResponse::originalSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalDiscount = breakdowns.stream()
                .map(CartItemBreakdownResponse::totalDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalPrice = context.calculateGrandTotal();

        return new CartQuoteResponse(breakdowns, subtotal, totalDiscount, finalPrice, context.getAppliedPromotions());
    }

    private List<CartItemBreakdownResponse> mapToBreakdown(CartContext context) {
        return context.getItems().stream()
                .map(item -> new CartItemBreakdownResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getOriginalUnitPrice(),
                        item.getOriginalSubtotal(),
                        item.getTotalDiscount(),
                        item.getFinalLinePrice()
                )).toList();
    }
}
