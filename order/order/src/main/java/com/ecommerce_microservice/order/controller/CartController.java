package com.ecommerce_microservice.order.controller;


import com.ecommerce_microservice.order.dto.CartItemRequest;
import com.ecommerce_microservice.order.model.CartItem;
import com.ecommerce_microservice.order.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
  private final CartService cartService;

  @PostMapping
  public ResponseEntity<String> addToCart(
          @RequestHeader("X-User-Id") String userId,
          @RequestBody CartItemRequest request
  ) {
    if (!cartService.addToCart(userId, request)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Unable to add item to cart.");
    }
    return ResponseEntity.status(HttpStatus.CREATED).body("Item added to cart successfully.");
  }

  @DeleteMapping("/items/{productId}")
  public ResponseEntity<Void> removeFromCart(@RequestHeader("X-User-Id") String userId,
                                             @PathVariable String productId) {
    boolean deleted = cartService.deleteItemFromCart(userId, productId);
    return deleted ?
            ResponseEntity.status(HttpStatus.NO_CONTENT).build() :
            ResponseEntity.status(HttpStatus.NOT_FOUND).build();
  }

  @GetMapping("/items")
  public ResponseEntity<List<CartItem>> getCartItems(@RequestHeader("X-User-Id") String userId) {
    List<CartItem> cartItems = cartService.getCartItems(userId);
    return ResponseEntity.ok(cartItems);
  }
}
