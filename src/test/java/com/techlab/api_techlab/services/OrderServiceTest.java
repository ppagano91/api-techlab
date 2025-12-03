package com.techlab.api_techlab.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.techlab.api_techlab.entities.Order;
import com.techlab.api_techlab.entities.Product;
import com.techlab.api_techlab.models.CreateOrderRequest;
import com.techlab.api_techlab.models.OrderItemRequest;
import com.techlab.api_techlab.repositories.IProductRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OrderServiceTest {

  @Autowired
  private OrderService orderService;

  @Autowired
  private IProductRepository productRepository;

  @Test
  void createOrderShouldDecreaseProductStockAndCalculateTotal() {
    Product product = new Product();
    product.setName("Producto Test");
    product.setDescription("Solo para pruebas");
    product.setStock(5);
    product.setPrice(100.0);
    product = productRepository.save(product);

    OrderItemRequest itemRequest = new OrderItemRequest();
    itemRequest.setProductId(product.getId());
    itemRequest.setQuantity(2);

    CreateOrderRequest request = new CreateOrderRequest();
    request.setItems(List.of(itemRequest));

    Order order = orderService.createOrder(request);

    assertNotNull(order.getId());
    assertEquals(200.0, order.getTotalAmount());
    assertEquals(1, order.getItems().size());
    assertEquals(2, order.getItems().get(0).getQuantity());

    Product updated = productRepository.findById(product.getId()).orElseThrow();
    assertEquals(3, updated.getStock());
  }
}
