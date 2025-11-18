package com.ecommerce_microservice.user.services;


import com.ecommerce_microservice.user.dto.AddressDto;
import com.ecommerce_microservice.user.dto.UserRequest;
import com.ecommerce_microservice.user.dto.UserResponse;
import com.ecommerce_microservice.user.model.Address;
import com.ecommerce_microservice.user.model.User;
import com.ecommerce_microservice.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;

  public List<UserResponse> fetchAllUsers() {
    return userRepository.findAll()
            .stream()
            .map(this::mapToUserResponse)
            .toList();

  }

  public User createNewUsers(UserRequest userRequest) {
    User user = new User();
    updateUserFromRequest(user, userRequest);
    userRepository.save(user);
    return user;
  }

  public Optional<UserResponse> fetchUser(String id) {
    return userRepository.findById(String.valueOf(id))
            .map(this::mapToUserResponse);
  }

  public User updateUsers(String id, UserRequest userRequest) {
    return userRepository.findById(id)
            .map(existingUser -> {
              updateUserFromRequest(existingUser, userRequest);
              return userRepository.save(existingUser);
            })
            .orElseThrow(() -> new RuntimeException("User not found"));
  }

  private void updateUserFromRequest(User user, UserRequest userRequest) {
    user.setFirstName(userRequest.getFirstName());
    user.setLastName(userRequest.getLastName());
    user.setEmail(userRequest.getEmail());
    user.setPhone(userRequest.getPhone());
    if (userRequest.getAddress() != null) {
      Address address = new Address();
      address.setStreet(userRequest.getAddress().getStreet());
      address.setCity(userRequest.getAddress().getCity());
      address.setState(userRequest.getAddress().getState());
      address.setZipCode(userRequest.getAddress().getZipCode());
      user.setAddress(address);
    }
  }

  private UserResponse mapToUserResponse(User user) {
    UserResponse userResponse = new UserResponse();
    userResponse.setId(String.valueOf(user.getId()));
    userResponse.setFirstName(user.getFirstName());
    userResponse.setLastName(user.getLastName());
    userResponse.setEmail(user.getEmail());
    userResponse.setPhone(user.getPhone());
    userResponse.setRole(user.getRole());
    if (user.getAddress() != null) {
      AddressDto addressDto = new AddressDto();
      addressDto.setStreet(user.getAddress().getStreet());
      addressDto.setCity(user.getAddress().getCity());
      addressDto.setState(user.getAddress().getState());
      addressDto.setZipCode(user.getAddress().getZipCode());
      userResponse.setAddress(addressDto);
    }
    return userResponse;
  }
}
