package com.eros.productapi.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderResponse {
    private Long orderId;
    private String customerName;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal totalAmount;
    private LocalDateTime orderedAt;
}
