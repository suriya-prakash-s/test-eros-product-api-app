package com.eros.productapi.service.impl;

import com.eros.productapi.dto.request.PlaceOrderRequest;
import com.eros.productapi.dto.response.OrderResponse;
import com.eros.productapi.entity.Order;
import com.eros.productapi.entity.Product;
import com.eros.productapi.exception.InsufficientStockException;
import com.eros.productapi.exception.ResourceNotFoundException;
import com.eros.productapi.repository.OrderRepository;
import com.eros.productapi.repository.ProductRepository;
import com.eros.productapi.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + request.getProductId()));

        if (product.getAvailableQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock. Available: " + product.getAvailableQuantity()
                    + ", Requested: " + request.getQuantity());
        }

        product.setAvailableQuantity(product.getAvailableQuantity() - request.getQuantity());
        productRepository.save(product);

        BigDecimal totalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = Order.builder()
                .customerName(request.getCustomerName())
                .product(product)
                .quantity(request.getQuantity())
                .totalAmount(totalAmount)
                .orderedAt(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        return OrderResponse.builder()
                .orderId(savedOrder.getId())
                .customerName(savedOrder.getCustomerName())
                .productId(product.getId())
                .productName(product.getName())
                .quantity(savedOrder.getQuantity())
                .totalAmount(savedOrder.getTotalAmount())
                .orderedAt(savedOrder.getOrderedAt())
                .build();
    }
}
