package com.eros.productapi.service;

import com.eros.productapi.dto.request.CreateProductRequest;
import com.eros.productapi.dto.request.UpdateProductQuantityRequest;
import com.eros.productapi.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(CreateProductRequest request);
    List<ProductResponse> getAllProducts();
    ProductResponse updateProductQuantity(Long productId, UpdateProductQuantityRequest request);
}
