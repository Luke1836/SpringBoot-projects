package com.example.store.dto.response;

import com.example.store.entity.CustomerOrder;
import com.example.store.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, String orderNumber, String customerName, OrderStatus status,
                             BigDecimal total, LocalDateTime createdAt, List<OrderItemResponse> items) {
    public static OrderResponse from(CustomerOrder order) {
        return new OrderResponse(order.getId(), order.getOrderNumber(), order.getCustomerName(),
                order.getStatus(), order.getTotal(), order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList());
    }
}
