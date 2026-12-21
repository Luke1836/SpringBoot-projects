package com.example.store.dto.request;

import jakarta.validation.constraints.*;

public class OrderItemRequest {
    @NotNull @Positive
    private Long productId;
    @NotNull @Min(1) @Max(10)
    private Integer quantity;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
