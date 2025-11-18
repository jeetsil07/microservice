package com.ecommerce_microservice.product.services;


import com.ecommerce_microservice.product.dto.ProductRequest;
import com.ecommerce_microservice.product.dto.ProductResponse;
import com.ecommerce_microservice.product.model.Product;
import com.ecommerce_microservice.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {
  private final ProductRepository productRepository;

  public ProductResponse createProduct(ProductRequest productRequest) {
    Product product = new Product();
    updateProductFromRequest(product, productRequest);
    Product savedProduct = productRepository.save(product);
    return mapToProductResponse(savedProduct);
  }

  private ProductResponse mapToProductResponse(Product savedProduct) {
    ProductResponse productResponse = new ProductResponse();
    productResponse.setId(savedProduct.getId());
    productResponse.setName(savedProduct.getName());
    productResponse.setDescription(savedProduct.getDescription());
    productResponse.setPrice(savedProduct.getPrice());
    productResponse.setStockQuantity(savedProduct.getStockQuantity());
    productResponse.setCategory(savedProduct.getCategory());
    productResponse.setImageUrl(savedProduct.getImageUrl());
    productResponse.setActive(savedProduct.getActive());
    return productResponse;
  }

  private void updateProductFromRequest(Product product, ProductRequest productRequest) {
    product.setName(productRequest.getName());
    product.setDescription(productRequest.getDescription());
    product.setPrice(productRequest.getPrice());
    product.setStockQuantity(productRequest.getStockQuantity());
    product.setCategory(productRequest.getCategory());
    product.setImageUrl(productRequest.getImageUrl());
  }

  public Optional<ProductResponse> updateProduct(ProductRequest productRequest, Long id) {
    return productRepository.findById(id)
            .map(existingProduct -> {
              updateProductFromRequest(existingProduct, productRequest);
              Product updatedProduct = productRepository.save(existingProduct);
              return mapToProductResponse(updatedProduct);
            });
  }

  public List<ProductResponse> getAllProducts() {
    return productRepository.findByActiveTrue().stream().map(this::mapToProductResponse).toList();
  }

  public boolean deleteProduct(Long id) {
    return productRepository.findById(id).map(product -> {;
      product.setActive(false);
      productRepository.save(product);
      return true;
    }).orElse(false);
  }

  public List<ProductResponse> getSearchProducts(String query) {
    return productRepository.searchProductByQuery(query).stream()
            .map(product -> mapToProductResponse(product))
            .toList();

  }

  public Optional<ProductResponse> getProductById(String id) {
    return productRepository.findByIdAndActiveTrue(Long.valueOf(id))
            .map(this::mapToProductResponse);
  }
}
