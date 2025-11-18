package com.ecommerce_microservice.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemResponse {
  private Long id;
  private Long productId;
  private String productName;
  private String productImage;
  private BigDecimal productPrice;
  private Integer quantity;
  private BigDecimal price;
}
