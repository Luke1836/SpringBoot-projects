package com.example.store.service.impl;

import com.example.store.dto.request.*;
import com.example.store.dto.response.*;
import com.example.store.entity.*;
import com.example.store.exception.ApiException;
import com.example.store.repository.*;
import com.example.store.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }
@Override
@Transactional
public OrderResponse placeOrder(CreateOrderRequest request) {

    CustomerOrder order = new CustomerOrder();
    BigDecimal orderTotal = BigDecimal.ZERO;

    for (OrderItemRequest item : request.getItems()) {

        // Find the product
        Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product with ID " + item.getProductId() + " was not found"
                ));

        int quantity = item.getQuantity();

        // Check stock availability
        if (product.getStockQty() < quantity) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "INSUFFICIENT_STOCK",
                    "Insufficient stock for product ID " + product.getId()
            );
        }

        // Calculate price using the database product price
        BigDecimal lineTotal = product.getPrice()
                .multiply(BigDecimal.valueOf(quantity));

        orderTotal = orderTotal.add(lineTotal);

        // Reduce product stock
        product.setStockQty(product.getStockQty() - quantity);

        // Create order item
        OrderItem orderItem = new OrderItem(
                product.getId(),
                product.getName(),
                product.getPrice(),
                quantity,
                lineTotal
        );

        order.addItem(orderItem);
    }

    // Set the total order amount
    order.setTotal(orderTotal);

    // Save the order
    CustomerOrder savedOrder = orderRepository.save(order);

    return OrderResponse.from(savedOrder);
}

    @Override
    public List<OrderResponse> getOrders() {
        return orderRepository.findAll(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "createdAt", "id"))
                .stream().map(OrderResponse::from).toList();
    }

    @Override
    public OrderResponse getOrder(Long id) {
        CustomerOrder order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND",
                        "Order with ID " + id + " was not found"));
        return OrderResponse.from(order);
    }

    @Override
@Transactional
public OrderResponse cancelOrder(Long id) {

    // Find the order
    CustomerOrder order = orderRepository.findById(id)
            .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "ORDER_NOT_FOUND",
                    "Order with ID " + id + " was not found"
            ));

    // Check whether the order is already cancelled
    if (order.getStatus() == OrderStatus.CANCELLED) {
        throw new ApiException(
                HttpStatus.CONFLICT,
                "ORDER_ALREADY_CANCELLED",
                "Order has already been cancelled"
        );
    }

    // Restore stock for each order item
    for (OrderItem item : order.getItems()) {

        Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "PRODUCT_NOT_FOUND",
                        "Product with ID " + item.getProductId() + " was not found"
                ));

        product.setStockQty(product.getStockQty() + item.getQuantity());
    }

    // Update order status
    order.setStatus(OrderStatus.CANCELLED);

    // Save the updated order
    CustomerOrder updatedOrder = orderRepository.save(order);

    return OrderResponse.from(updatedOrder);
}

    private Map<String, Object> problem(Long productId, int requested, int available, String reason) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("productId", productId);
        detail.put("requested", requested);
        detail.put("available", available);
        detail.put("reason", reason);
        return detail;
    }
}
