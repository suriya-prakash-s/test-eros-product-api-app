package com.eros.productapi.service;

import com.eros.productapi.dto.request.PlaceOrderRequest;
import com.eros.productapi.dto.response.OrderResponse;

public interface OrderService {
    OrderResponse placeOrder(PlaceOrderRequest request);
}
