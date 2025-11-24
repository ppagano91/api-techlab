package com.techlab.api_techlab.loaders;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techlab.api_techlab.entities.Product;
import com.techlab.api_techlab.repositories.IProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@Profile("dev") // Para activar la carga debe estar definido "spring.profiles.active=dev" en application.properties
public class DataLoader implements CommandLineRunner {

  private final IProductRepository repository;
  private final ObjectMapper objectMapper;

  public DataLoader(IProductRepository repository, ObjectMapper objectMapper) {
    this.repository = repository;
    this.objectMapper = objectMapper;
  }

  @Override
  public void run(String... args) throws Exception {

    // Evita duplicar datos si reinicias la app
    if (this.repository.count() > 0) {
      return;
    }

    InputStream dataStream = getClass().getResourceAsStream("/data/data.json");

    List<Product> products = objectMapper.readValue(
        dataStream,
        new TypeReference<List<Product>>() {}
    );

    this.repository.saveAll(products);

    System.out.println("📌 DB poblada con " + products.size() + " productos desde data.json");
  }
}
