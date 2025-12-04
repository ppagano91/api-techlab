package com.techlab.api_techlab.services;

import com.techlab.api_techlab.entities.Order;
import com.techlab.api_techlab.entities.OrderItem;
import com.techlab.api_techlab.entities.Product;
import com.techlab.api_techlab.exceptions.InsufficientStockException;
import com.techlab.api_techlab.exceptions.InvalidOrderException;
import com.techlab.api_techlab.exceptions.OrderNotFoundException;
import com.techlab.api_techlab.exceptions.ProductNotFoundException;
import com.techlab.api_techlab.models.CreateOrderRequest;
import com.techlab.api_techlab.models.OrderItemRequest;
import com.techlab.api_techlab.repositories.IOrderRepository;
import com.techlab.api_techlab.repositories.IProductRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final IOrderRepository orderRepository;
  private final IProductRepository productRepository;

  public OrderService(IOrderRepository orderRepository, IProductRepository productRepository) {
    this.orderRepository = orderRepository;
    this.productRepository = productRepository;
  }

  @Transactional
  public Order createOrder(CreateOrderRequest request) {
    if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
      throw new InvalidOrderException("El pedido debe incluir al menos un producto.");
    }

    validateQuantities(request.getItems());

    List<Long> productIds = request.getItems()
        .stream()
        .map(OrderItemRequest::getProductId)
        .toList();

    Map<Long, Product> productsById = productRepository.findAllById(productIds)
        .stream()
        .collect(Collectors.toMap(Product::getId, Function.identity()));

    Order order = new Order();
    double totalAmount = 0.0;

    for (OrderItemRequest itemRequest : request.getItems()) {
      Product product = productsById.get(itemRequest.getProductId());

      if (product == null) {
        throw new ProductNotFoundException("El producto con id " + itemRequest.getProductId() + " no existe.");
      }

      int requestedQty = itemRequest.getQuantity();
      if (product.getStock() == null || product.getStock() < requestedQty) {
        throw new InsufficientStockException("No hay stock suficiente para el producto " + product.getName());
      }

      product.setStock(product.getStock() - requestedQty);

      double unitPrice = product.getPrice() != null ? product.getPrice() : 0.0;

      OrderItem orderItem = new OrderItem();
      orderItem.setProduct(product);
      orderItem.setQuantity(requestedQty);
      orderItem.setUnitPrice(unitPrice);
      orderItem.setLineTotal(unitPrice * requestedQty);

      order.addItem(orderItem);
      totalAmount += orderItem.getLineTotal();
    }

    order.setTotalAmount(totalAmount);

    Order savedOrder = orderRepository.save(order);
    productRepository.saveAll(productsById.values());
    return savedOrder;
  }

  public List<Order> getAll() {
    return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
  }

  public Order getById(Long id) {
    if (id == null || id <= 0) {
      throw new InvalidOrderException("El id del pedido debe ser un número entero positivo.");
    }

    return orderRepository.findById(id)
        .orElseThrow(() -> new OrderNotFoundException("El pedido con id " + id + " no existe."));
  }

  private void validateQuantities(List<OrderItemRequest> items) {
    boolean hasInvalidProductId = items.stream()
        .anyMatch(item -> item.getProductId() == null || item.getProductId() <= 0);

    if (hasInvalidProductId) {
      throw new InvalidOrderException("Cada producto debe tener un id válido.");
    }

    boolean hasInvalidQuantity = items.stream()
        .anyMatch(item -> item.getQuantity() == null || item.getQuantity() <= 0);

    if (hasInvalidQuantity) {
      throw new InvalidOrderException("Cada producto debe tener una cantidad mayor a 0.");
    }

    boolean hasDuplicatedProduct = items.stream()
        .collect(Collectors.groupingBy(OrderItemRequest::getProductId, Collectors.counting()))
        .values()
        .stream()
        .anyMatch(count -> count > 1);

    if (hasDuplicatedProduct) {
      throw new InvalidOrderException("No se permiten productos duplicados dentro del mismo pedido.");
    }
  }
}
