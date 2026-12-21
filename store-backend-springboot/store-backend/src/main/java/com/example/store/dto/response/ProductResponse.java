package com.example.store.dto.response;

import com.example.store.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(Long id, String sku, String name, String category,
                              BigDecimal price, Integer stockQty, Boolean active, LocalDateTime createdAt) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getCategory(),
                p.getPrice(), p.getStockQty(), p.getActive(), p.getCreatedAt());
    }
}
