package com.example.store.service.impl;

import com.example.store.dto.request.ProductRequest;
import com.example.store.dto.response.*;
import com.example.store.entity.Product;
import com.example.store.exception.ApiException;
import com.example.store.repository.ProductRepository;
import com.example.store.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public PageResponse<ProductResponse> getProducts(String q, String category, Pageable pageable) {
        return PageResponse.from(productRepository.searchActive(blankToNull(category), blankToNull(q), pageable),
                ProductResponse::from);
    }

    @Override
    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND",
                        "Product with ID " + id + " was not found"));
        return ProductResponse.from(product);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        String sku = request.getSku().trim();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_SKU",
                    "A product with SKU " + sku + " already exists");
        }
        Product product = new Product(sku, request.getName(), request.getCategory(),
                request.getPrice(), request.getStockQty());
        return ProductResponse.from(productRepository.saveAndFlush(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findByIdForUpdate(id)
                .filter(product -> Boolean.TRUE.equals(product.getActive()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND",
                        "Product with ID " + id + " was not found"));

        String sku = request.getSku().trim();
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_SKU",
                    "A product with SKU " + sku + " already exists");
        }

        product.setSku(sku);
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setStockQty(request.getStockQty());
        return ProductResponse.from(productRepository.saveAndFlush(product));
    }

    @Override
    @Transactional
    public void deactivateProduct(Long id) {
        Product product = productRepository.findByIdForUpdate(id)
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND",
                        "Product with ID " + id + " was not found"));
        product.setActive(false);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
