package com.ecommerce_microservice.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDto {
  private long id;
  private String productId;
  private int quantity;
  private BigDecimal price;
  private BigDecimal subtotal;
}
