package com.ecommerce_microservice.order.services;

import com.ecommerce_microservice.order.dto.OrderItemDto;
import com.ecommerce_microservice.order.dto.OrderResponse;
import com.ecommerce_microservice.order.model.OrderStatus;
import com.ecommerce_microservice.order.model.CartItem;
import com.ecommerce_microservice.order.model.OrderItem;
import com.ecommerce_microservice.order.model.Order;
import com.ecommerce_microservice.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {
  private final CartService cartService;
  private final OrderRepository orderRepository;

  @Transactional
  public Optional<OrderResponse> createOrder(String userId) {
    //validation for cart Items and users
    List<CartItem> cartItems = cartService.getCartItems(userId);
    if (cartItems.isEmpty()) {
      return Optional.empty();
    }
//    Optional<User> userOptional = userRepository.findById(Long.valueOf(userId));
//    if (userOptional.isEmpty()) {
//      return Optional.empty();
//    }
//    User user = userOptional.get();

    //calculate total amount
    BigDecimal totalPrice = cartItems.stream()
            .map(CartItem::getPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

//    create order
    Order order = new Order();
    order.setUserId(userId);
    order.setStatus(OrderStatus.CONFIRMED);
    order.setTotalAmount(totalPrice);
    List<OrderItem> orderItems = cartItems.stream()
            .map(
            item -> new OrderItem(
                    null,
                   item.getProductId(),
                    item.getQuantity(),
                    item.getPrice(),
                    order
            )).toList();

    order.setOrderItems(orderItems);
    Order savedOrder = orderRepository.save(order);

//    clear the cart
    cartService.clearCart(userId);

    //prepare response
    return Optional.of(maopToOrderResponse(savedOrder));
  }

  private OrderResponse maopToOrderResponse(Order order) {
    return new OrderResponse(
            order.getId(),
            order.getTotalAmount(),
            order.getStatus(),
            order.getOrderItems().stream()
                    .map( item -> new OrderItemDto(
                            item.getId(),
                            item.getProductId(),
                            item.getQuantity(),
                            item.getPrice(),
                            item.getPrice().multiply(new BigDecimal(item.getQuantity()))
                    )).toList(),
            order.getCreatedAt()
    );
  }
}
