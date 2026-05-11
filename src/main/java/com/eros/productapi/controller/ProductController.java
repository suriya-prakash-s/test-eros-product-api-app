package com.eros.productapi.controller;

import com.eros.productapi.dto.request.CreateProductRequest;
import com.eros.productapi.dto.request.UpdateProductQuantityRequest;
import com.eros.productapi.dto.response.ProductResponse;
import com.eros.productapi.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product APIs", description = "Operations for managing products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PatchMapping("/{productId}/quantity")
    @Operation(summary = "Update product quantity")
    public ResponseEntity<ProductResponse> updateProductQuantity(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductQuantityRequest request) {
        return ResponseEntity.ok(productService.updateProductQuantity(productId, request));
    }
}
