package com.techlab.api_techlab.repositories;

import com.techlab.api_techlab.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IProductRepository extends JpaRepository<Product, Long> {

  // 🔍 Query methods (búsquedas automáticas)
  // https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
  List<Product> findByNameContainingIgnoreCase(String name);
  List<Product> findByDescriptionContainingIgnoreCase(String description);
  List<Product> findByPrice(Double price);
}
