package com.ecommerce_microservice.user.controller;


import com.ecommerce_microservice.user.dto.UserRequest;
import com.ecommerce_microservice.user.dto.UserResponse;
import com.ecommerce_microservice.user.model.User;
import com.ecommerce_microservice.user.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
  private final UserService userService;

  @GetMapping
  public ResponseEntity<List<UserResponse>> getAllUsers() {
    return new ResponseEntity<>(userService.fetchAllUsers(), HttpStatus.OK);
  }

  @GetMapping("/{id}")
  public ResponseEntity<UserResponse> getUser(@PathVariable String id) {
    return userService.fetchUser(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<String> createUsers(@RequestBody UserRequest userRequest) {
    User newUser = userService.createNewUsers(userRequest);
    log.info("new user created: {}", newUser);

    return new ResponseEntity<>("user added successfully", HttpStatus.CREATED);
  }

  @PutMapping ("/{id}")
  public ResponseEntity<String> updateUsers(@PathVariable String id, @RequestBody UserRequest userRequest) {
    User updatedUser = userService.updateUsers(id, userRequest);
    if (updatedUser == null) {
      return new ResponseEntity<>("user not found", HttpStatus.NOT_FOUND);
    }
    log.info("user updated: {}", updatedUser);
    return new ResponseEntity<>("user updated successfully", HttpStatus.OK);
  }
}
