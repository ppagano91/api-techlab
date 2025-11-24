package com.techlab.api_techlab.services;

import com.techlab.api_techlab.exceptions.InvalidProductException;
import com.techlab.api_techlab.exceptions.ProductNotFoundException;
import com.techlab.api_techlab.entities.Product;
import com.techlab.api_techlab.repositories.IProductRepository;
import com.techlab.api_techlab.utils.ProductValidator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
  private final IProductRepository repository;

  public ProductService(IProductRepository repo) {

    this.repository = repo;
  }

  public List<Product> getAll(String name, String description, Double price) {
    if ((name == null || name.isBlank()) &&
        (description == null || description.isBlank()) &&
        price == null) {
      return repository.findAll();
    }

    List<Product> products = repository.findAll();

    if (name != null && !name.isBlank()) {
      products = products.stream()
          .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
          .toList();
    }

    if (description != null && !description.isBlank()) {
      products = products.stream()
          .filter(p -> p.getDescription().toLowerCase().contains(description.toLowerCase()))
          .toList();
    }

    if (price != null) {
      products = products.stream()
          .filter(p -> p.getPrice().equals(price))
          .toList();
    }

    return products;
  }


  public Product getById(Long id) {
    if (id == null || id <= 0) {
      throw new InvalidProductException("El id debe ser un número entero positivo.");
    }

    return repository.findById(id)
        .orElseThrow(() -> new ProductNotFoundException("El producto con id " + id + " no existe."));
  }


  public Product addProduct(Product product) {
    ProductValidator.validate(product);
    return this.repository.save(product);
  }

  public Product updateProduct(Long id, Product productData) {

    if (id <= 0) {
      throw new InvalidProductException("El id debe ser un número entero positivo.");
    }

    Product foundProduct = this.repository.findById(id)
        .orElseThrow(() -> new ProductNotFoundException("El producto con id " + id + " no existe."));

    if (foundProduct == null) {
      throw new ProductNotFoundException("El producto con id " + id + " no existe.");
    }

    ProductValidator.validate(foundProduct);

    this.repository.save(foundProduct);

    return foundProduct;
  }

  public Product deleteProduct(Long id){
    if (id <= 0) {
      throw new InvalidProductException("El id debe ser un número entero positivo.");
    }

    Optional<Product> foundProduct = this.repository.findById(id);

    if (foundProduct.isEmpty()) {
      throw new ProductNotFoundException("El producto con id " + id + " no existe.");
    }

    Product product = foundProduct.get();

    this.repository.delete(product);

    return product;
  }

}
