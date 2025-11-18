package com.ecommerce_microservice.product.repository;

import com.ecommerce_microservice.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

  List<Product> findByActiveTrue();

  @Query("SELECT p FROM products p WHERE p.active = true AND " +
          "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
          "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
          "LOWER(p.category) LIKE LOWER(CONCAT('%', :query, '%')))")
  Optional<Product> searchProductByQuery(String query);

  Optional<Product> findByIdAndActiveTrue(Long id);
}
