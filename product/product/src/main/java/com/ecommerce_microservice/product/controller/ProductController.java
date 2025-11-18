package com.ecommerce_microservice.product.controller;

import com.ecommerce_microservice.product.dto.ProductRequest;
import com.ecommerce_microservice.product.dto.ProductResponse;
import com.ecommerce_microservice.product.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {
  private final ProductService ProductService;

  @PostMapping
  public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest productRequest) {
    return new ResponseEntity<ProductResponse>(ProductService.createProduct(productRequest), HttpStatus.CREATED);
  }

  @PutMapping("/{id}")
  public ResponseEntity<ProductResponse> UpdateProduct(@RequestBody ProductRequest productRequest, @PathVariable Long id) {
    return ProductService.updateProduct(productRequest,id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @GetMapping
  public ResponseEntity<List<ProductResponse>> getAllProduct() {
    return ResponseEntity.ok(ProductService.getAllProducts());
  }
  @GetMapping("/{id}")
  public ResponseEntity<ProductResponse> getProductById(@PathVariable String id) {
    return ProductService.getProductById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
    return ProductService.deleteProduct(id)? ResponseEntity.noContent().build():ResponseEntity.notFound().build();
  }

  @GetMapping("/search")
  public ResponseEntity<List<ProductResponse>> getSearchProducts(@RequestParam String query) {
    return ResponseEntity.ok(ProductService.getSearchProducts(query));
  }
}
