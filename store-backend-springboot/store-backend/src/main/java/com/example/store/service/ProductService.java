package com.example.store.service;

import com.example.store.dto.request.ProductRequest;
import com.example.store.dto.response.*;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    PageResponse<ProductResponse> getProducts(String q, String category, Pageable pageable);
    ProductResponse getProduct(Long id);
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deactivateProduct(Long id);
}
