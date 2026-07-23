package com.example.promoquoter.service;

import com.example.promoquoter.domain.entity.Product;
import com.example.promoquoter.dto.request.ProductCreateRequest;

public interface ProductService {
    Product createProduct(ProductCreateRequest request);
}
