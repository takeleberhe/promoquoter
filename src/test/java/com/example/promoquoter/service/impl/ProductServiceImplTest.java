package com.example.promoquoter.service.impl;

import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.domain.enums.ProductCategory;
import com.example.promoquoter.dto.request.ProductCreateRequest;
import com.example.promoquoter.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void shouldCreateNewProductWhenNameNotFound() {
        ProductCreateRequest request = new ProductCreateRequest(
                "New Product",
                ProductCategory.ELECTRONICS,
                BigDecimal.valueOf(99.99),
                10
        );

        when(productRepository.findByNameIgnoreCase("New Product")).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product created = productService.createProduct(request);

        assertThat(created).isNotNull();
        assertThat(created.getName()).isEqualTo("New Product");
        assertThat(created.getCategory()).isEqualTo(ProductCategory.ELECTRONICS);
        assertThat(created.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(99.99));
        assertThat(created.getStock()).isEqualTo(10);
    }

    @Test
    void shouldRestockExistingProductWhenNameFound() {
        UUID existingId = UUID.randomUUID();
        Product existing = new Product();
        existing.setId(existingId);
        existing.setName("Existing Product");
        existing.setCategory(ProductCategory.GENERAL);
        existing.setPrice(BigDecimal.valueOf(20.00));
        existing.setStock(5);

        ProductCreateRequest request = new ProductCreateRequest(
                "existing product",
                ProductCategory.GENERAL,
                BigDecimal.valueOf(30.00),
                7
        );

        when(productRepository.findByNameIgnoreCase("existing product")).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updated = productService.createProduct(request);

        assertThat(updated.getId()).isEqualTo(existingId);
        assertThat(updated.getName()).isEqualTo("Existing Product");
        assertThat(updated.getStock()).isEqualTo(12);
        assertThat(updated.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(30.00));
    }
}
