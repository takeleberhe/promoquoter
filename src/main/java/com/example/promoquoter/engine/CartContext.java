package com.example.promoquoter.engine;

import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.domain.enums.CustomerSegment;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
@Getter
public class CartContext {

    private final CustomerSegment customerSegment;
    private final List<CartItemContext> items;
    private final List<String> appliedPromotions = new ArrayList<>();

    public CartContext(CustomerSegment customerSegment, List<CartItemContext> items) {
        this.customerSegment = customerSegment;
        this.items = items;
    }

    public CustomerSegment getCustomerSegment() { return customerSegment; }
    public List<CartItemContext> getItems() { return items; }
    public List<String> getAppliedPromotions() { return appliedPromotions; }

    public void addAuditLog(String log) {
        this.appliedPromotions.add(log);
    }

    public BigDecimal calculateGrandTotal() {
        return items.stream()
                .map(CartItemContext::getFinalLinePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Inner class tracking per-item price dynamics
    public static class CartItemContext {
        private final Product product;
        private final int quantity;
        private final BigDecimal originalUnitPrice;
        private BigDecimal totalDiscount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        public CartItemContext(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
            this.originalUnitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
        }

        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public BigDecimal getOriginalUnitPrice() { return originalUnitPrice; }
        public BigDecimal getTotalDiscount() { return totalDiscount; }

        public BigDecimal getOriginalSubtotal() {
            return originalUnitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        }

        public BigDecimal getFinalLinePrice() {
            BigDecimal price = getOriginalSubtotal().subtract(totalDiscount);
            return price.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : price.setScale(2, RoundingMode.HALF_UP);
        }

        public void applyDiscount(BigDecimal amount) {
            this.totalDiscount = this.totalDiscount.add(amount).setScale(2, RoundingMode.HALF_UP);
            // Invariant: Total discount cannot exceed the line item subtotal
            if (this.totalDiscount.compareTo(getOriginalSubtotal()) > 0) {
                this.totalDiscount = getOriginalSubtotal();
            }
        }
    }
}