package com.ecommerce_microservice.order.services;


import com.ecommerce_microservice.order.clients.ProductServiceClient;
import com.ecommerce_microservice.order.clients.UserServiceClient;
import com.ecommerce_microservice.order.dto.CartItemRequest;
import com.ecommerce_microservice.order.dto.ProductResponse;
import com.ecommerce_microservice.order.dto.UserResponse;
import com.ecommerce_microservice.order.model.CartItem;
import com.ecommerce_microservice.order.repository.CartRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {
  private final CartRepository cartRepository;
  private final ProductServiceClient productServiceClient;
  private final UserServiceClient userServiceClient;
  int attempt = 0;

//  @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallback")
  @Retry(name = "retryBreaker", fallbackMethod = "addToCartFallback")
  public boolean addToCart(String userId, CartItemRequest request) {
    System.out.println("Attempt count"+ ++attempt);
    //look for product and user validation
    ProductResponse productResponse = productServiceClient.getProductDetails(request.getProductId());
    if (productResponse == null) {
      return false;
    }

    if(productResponse.getStockQuantity()< request.getQuantity() ){
      return false;
    }
//
    UserResponse userResponse = userServiceClient.getUserDetails(userId);
    if (userResponse == null) {
      return false;
    }
//    User user = userOpt.get();

    CartItem existingCartItem = cartRepository.findByUserIdAndProductId(userId,request.getProductId());
    if (existingCartItem != null) {
      // Update quantity if item already in cart
      existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
      existingCartItem.setPrice(BigDecimal.valueOf(10000.00));
      cartRepository.save(existingCartItem);
    } else {
      // Add new item to cart
      CartItem newCartItem = new CartItem();
      newCartItem.setUserId(userId);
      newCartItem.setProductId(request.getProductId());
      newCartItem.setQuantity(request.getQuantity());
      newCartItem.setPrice(BigDecimal.valueOf(10000.00));
      cartRepository.save(newCartItem);
    }
    return true;
  }
  public boolean addToCartFallback(String userId, CartItemRequest request, Exception exception){
    exception.printStackTrace();
    return false;
  }

  @Transactional
  public boolean deleteItemFromCart(String userId, String productId) {
    CartItem cartItem = cartRepository.findByUserIdAndProductId(userId, productId);
    if (cartItem != null) {
      cartRepository.delete(cartItem);
      return true;
    }
    return false;
  }

  public List<CartItem> getCartItems(String userId) {
    return cartRepository.findByUserId(userId);
  }

  public void clearCart(String userId) {
    cartRepository.deleteByUserId(userId);
  }
}
