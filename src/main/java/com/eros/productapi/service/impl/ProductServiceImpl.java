package com.eros.productapi.service.impl;

import com.eros.productapi.dto.request.CreateProductRequest;
import com.eros.productapi.dto.request.UpdateProductQuantityRequest;
import com.eros.productapi.dto.response.ProductResponse;
import com.eros.productapi.entity.Product;
import com.eros.productapi.exception.ResourceNotFoundException;
import com.eros.productapi.repository.ProductRepository;
import com.eros.productapi.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .availableQuantity(request.getAvailableQuantity())
                .build();
        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponse updateProductQuantity(Long productId, UpdateProductQuantityRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + productId));
        product.setAvailableQuantity(request.getAvailableQuantity());
        Product updated = productRepository.save(product);
        return toResponse(updated);
    }

    public ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .availableQuantity(product.getAvailableQuantity())
                .build();
    }
}
