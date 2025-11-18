package com.ecommerce_microservice.order.dto;

import lombok.Data;

@Data
public class CartItemRequest {
  private String productId;
  private int quantity;
}
