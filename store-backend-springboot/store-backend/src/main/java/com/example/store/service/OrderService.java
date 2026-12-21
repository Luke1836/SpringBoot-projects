package com.example.store.service;

import com.example.store.dto.request.CreateOrderRequest;
import com.example.store.dto.response.OrderResponse;
import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(CreateOrderRequest request);
    List<OrderResponse> getOrders();
    OrderResponse getOrder(Long id);
    OrderResponse cancelOrder(Long id);
}
