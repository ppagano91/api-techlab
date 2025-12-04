package com.techlab.api_techlab.controllers;

import com.techlab.api_techlab.entities.Order;
import com.techlab.api_techlab.models.CreateOrderRequest;
import com.techlab.api_techlab.services.OrderService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping
  public Map<String, Object> createOrder(@RequestBody CreateOrderRequest request) {
    Order createdOrder = orderService.createOrder(request);

    Map<String, Object> response = new HashMap<>();
    response.put("error", false);
    response.put("status_code", 201);
    response.put("message", "Pedido creado correctamente");
    response.put("order", createdOrder);

    return response;
  }

  @GetMapping
  public Map<String, Object> getOrders() {
    List<Order> orders = orderService.getAll();

    Map<String, Object> response = new HashMap<>();
    response.put("error", false);
    response.put("status_code", 200);
    response.put("orders", orders);

    return response;
  }

  @GetMapping("/{id}")
  public Map<String, Object> getOrderById(@PathVariable Long id) {
    Order order = orderService.getById(id);

    Map<String, Object> response = new HashMap<>();
    response.put("error", false);
    response.put("status_code", 200);
    response.put("order", order);

    return response;
  }
}
