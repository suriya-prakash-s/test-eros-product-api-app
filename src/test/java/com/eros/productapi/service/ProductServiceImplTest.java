package com.eros.productapi.service;

import com.eros.productapi.dto.request.CreateProductRequest;
import com.eros.productapi.dto.request.UpdateProductQuantityRequest;
import com.eros.productapi.dto.response.ProductResponse;
import com.eros.productapi.entity.Product;
import com.eros.productapi.exception.ResourceNotFoundException;
import com.eros.productapi.repository.ProductRepository;
import com.eros.productapi.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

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
    void createProduct_shouldReturnProductResponse() {
        CreateProductRequest request = new CreateProductRequest();
        request.setName("Laptop");
        request.setPrice(new BigDecimal("75000.00"));
        request.setAvailableQuantity(50);

        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponse response = productService.createProduct(request);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Laptop");
        assertThat(response.getPrice()).isEqualByComparingTo("75000.00");
        assertThat(response.getAvailableQuantity()).isEqualTo(50);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void getAllProducts_shouldReturnList() {
        when(productRepository.findAll()).thenReturn(List.of(sampleProduct));

        List<ProductResponse> responses = productService.getAllProducts();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getName()).isEqualTo("Laptop");
    }

    @Test
    void getAllProducts_whenEmpty_shouldReturnEmptyList() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<ProductResponse> responses = productService.getAllProducts();

        assertThat(responses).isEmpty();
    }

    @Test
    void updateProductQuantity_shouldUpdateAndReturnResponse() {
        UpdateProductQuantityRequest request = new UpdateProductQuantityRequest();
        request.setAvailableQuantity(100);

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse response = productService.updateProductQuantity(1L, request);

        assertThat(response.getAvailableQuantity()).isEqualTo(100);
        verify(productRepository).save(sampleProduct);
    }

    @Test
    void updateProductQuantity_whenProductNotFound_shouldThrow() {
        UpdateProductQuantityRequest request = new UpdateProductQuantityRequest();
        request.setAvailableQuantity(10);

        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProductQuantity(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
