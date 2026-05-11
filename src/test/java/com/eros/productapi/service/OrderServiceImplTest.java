package com.eros.productapi.service;

import com.eros.productapi.dto.request.PlaceOrderRequest;
import com.eros.productapi.dto.response.OrderResponse;
import com.eros.productapi.entity.Order;
import com.eros.productapi.entity.Product;
import com.eros.productapi.exception.InsufficientStockException;
import com.eros.productapi.exception.ResourceNotFoundException;
import com.eros.productapi.repository.OrderRepository;
import com.eros.productapi.repository.ProductRepository;
import com.eros.productapi.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(new BigDecimal("75000.00"))
                .availableQuantity(50)
                .build();
    }

    @Test
    void placeOrder_shouldReduceStockAndReturnSummary() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setCustomerName("Suriya");
        request.setProductId(1L);
        request.setQuantity(2);

        Order savedOrder = Order.builder()
                .id(101L)
                .customerName("Suriya")
                .product(sampleProduct)
                .quantity(2)
                .totalAmount(new BigDecimal("150000.00"))
                .orderedAt(LocalDateTime.now())
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.placeOrder(request);

        assertThat(response.getOrderId()).isEqualTo(101L);
        assertThat(response.getCustomerName()).isEqualTo("Suriya");
        assertThat(response.getProductName()).isEqualTo("Laptop");
        assertThat(response.getQuantity()).isEqualTo(2);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("150000.00");
        assertThat(sampleProduct.getAvailableQuantity()).isEqualTo(48); // 50 - 2
    }

    @Test
    void placeOrder_whenProductNotFound_shouldThrow() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setCustomerName("Suriya");
        request.setProductId(99L);
        request.setQuantity(1);

        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void placeOrder_whenInsufficientStock_shouldThrow() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setCustomerName("Suriya");
        request.setProductId(1L);
        request.setQuantity(100); // more than available (50)

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        assertThatThrownBy(() -> orderService.placeOrder(request))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    void placeOrder_exactQuantity_shouldSucceed() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setCustomerName("Suriya");
        request.setProductId(1L);
        request.setQuantity(50); // exactly available

        Order savedOrder = Order.builder()
                .id(102L)
                .customerName("Suriya")
                .product(sampleProduct)
                .quantity(50)
                .totalAmount(new BigDecimal("3750000.00"))
                .orderedAt(LocalDateTime.now())
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.placeOrder(request);

        assertThat(response.getQuantity()).isEqualTo(50);
        assertThat(sampleProduct.getAvailableQuantity()).isEqualTo(0);
    }
}
