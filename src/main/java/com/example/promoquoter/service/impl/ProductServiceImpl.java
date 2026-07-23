package com.example.promoquoter.service.impl;

import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.dto.request.ProductCreateRequest;
import com.example.promoquoter.repository.ProductRepository;
import com.example.promoquoter.service.ProductService;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(ProductCreateRequest request) {
        String trimmedName = request.name().trim();

        return productRepository.findByNameIgnoreCase(trimmedName)
                .map(existingProduct -> {
                    // Restock existing product
                    existingProduct.setStock(existingProduct.getStock() + request.stock());
                    existingProduct.setPrice(request.price());
                    return productRepository.save(existingProduct);
                })
                .orElseGet(() -> {
                    // Create new product
                    Product newProduct = new Product(
                            trimmedName,
                            request.category(),
                            request.price(),
                            request.stock()
                    );
                    return productRepository.save(newProduct);
                });
    }
}

