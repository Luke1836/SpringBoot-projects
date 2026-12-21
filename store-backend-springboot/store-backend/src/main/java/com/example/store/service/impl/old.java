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
        // Aggregate duplicate product IDs so stock is checked against the total requested quantity.
        Map<Long, Integer> requested = new TreeMap<>();
        for (OrderItemRequest item : request.getItems()) {
            requested.merge(item.getProductId(), item.getQuantity(), Integer::sum);
        }

        // Acquire row locks in ascending ID order to reduce deadlock risk.
        Map<Long, Product> lockedProducts = new LinkedHashMap<>();
        for (Long productId : requested.keySet()) {
            productRepository.findByIdForUpdate(productId)
                    .ifPresent(product -> lockedProducts.put(productId, product));
        }

        List<Map<String, Object>> problems = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : requested.entrySet()) {
            Long productId = entry.getKey();
            int quantity = entry.getValue();
            Product product = lockedProducts.get(productId);

            if (product == null) {
                problems.add(problem(productId, quantity, 0, "PRODUCT_NOT_FOUND"));
            } else if (!Boolean.TRUE.equals(product.getActive())) {
                problems.add(problem(productId, quantity, product.getStockQty(), "PRODUCT_INACTIVE"));
            } else if (product.getStockQty() < quantity) {
                problems.add(problem(productId, quantity, product.getStockQty(), "INSUFFICIENT_STOCK"));
            }
        }

        if (!problems.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "ORDER_VALIDATION_FAILED",
                    "One or more items cannot be ordered", problems);
        }

        CustomerOrder order = new CustomerOrder(request.getCustomerName().trim());
        BigDecimal orderTotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : requested.entrySet()) {
            Product product = lockedProducts.get(entry.getKey());
            int quantity = entry.getValue();
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            orderTotal = orderTotal.add(lineTotal);

            product.setStockQty(product.getStockQty() - quantity);
            order.addItem(new OrderItem(product.getId(), product.getName(),
                    product.getPrice(), quantity, lineTotal));
        }

        order.setTotal(orderTotal);
        CustomerOrder saved = orderRepository.saveAndFlush(order);
        saved.setOrderNumber(String.format("SK-%04d", saved.getId()));
        return OrderResponse.from(orderRepository.saveAndFlush(saved));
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
        CustomerOrder order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND",
                        "Order with ID " + id + " was not found"));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "ORDER_ALREADY_CANCELLED",
                    "Order " + id + " has already been cancelled");
        }

        // Lock products in ascending order before restoring stock.
        List<Long> productIds = order.getItems().stream()
                .map(OrderItem::getProductId).distinct().sorted().toList();
        Map<Long, Product> products = new HashMap<>();
        for (Long productId : productIds) {
            productRepository.findByIdForUpdate(productId).ifPresent(p -> products.put(productId, p));
        }

        for (OrderItem item : order.getItems()) {
            Product product = products.get(item.getProductId());
            if (product == null) {
                throw new ApiException(HttpStatus.CONFLICT, "ORDER_PRODUCT_MISSING",
                        "Cannot restore stock because a product from this order no longer exists");
            }
            product.setStockQty(Math.addExact(product.getStockQty(), item.getQuantity()));
        }

        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orderRepository.saveAndFlush(order));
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
