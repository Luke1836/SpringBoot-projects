package com.example.store.controller;

import com.example.store.dto.request.ProductRequest;
import com.example.store.dto.response.*;
import com.example.store.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@Validated
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) { this.productService = productService; }

    @GetMapping
    public PageResponse<ProductResponse> getProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        if (!java.util.Set.of("id", "name", "price", "createdAt", "stockQty", "category").contains(sortBy)) {
            throw new com.example.store.exception.ApiException(HttpStatus.BAD_REQUEST,
                    "INVALID_SORT_FIELD", "Unsupported sort field");
        }
        Sort.Direction sortDirection;
        try { sortDirection = Sort.Direction.fromString(direction); }
        catch (IllegalArgumentException ex) {
            throw new com.example.store.exception.ApiException(HttpStatus.BAD_REQUEST,
                    "INVALID_SORT_DIRECTION", "Sort direction must be 'asc' or 'desc'");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy).and(Sort.by("id")));
        return productService.getProducts(q, category, pageable);
    }

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable @Min(1) Long id) {
        return productService.getProduct(id);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable @Min(1) Long id,
                                         @Valid @RequestBody ProductRequest request) {
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateProduct(@PathVariable @Min(1) Long id) {
        productService.deactivateProduct(id);
        return ResponseEntity.noContent().build();
    }
}
