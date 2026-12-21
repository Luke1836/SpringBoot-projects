package com.example.store.dto.response;

import com.example.store.entity.OrderItem;
import java.math.BigDecimal;

public record OrderItemResponse(Long id, Long productId, String productName,
                                BigDecimal unitPrice, Integer quantity, BigDecimal lineTotal) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(item.getId(), item.getProductId(), item.getProductName(),
                item.getUnitPrice(), item.getQuantity(), item.getLineTotal());
    }
}
