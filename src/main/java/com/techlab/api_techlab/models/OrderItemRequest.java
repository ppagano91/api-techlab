package com.techlab.api_techlab.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemRequest {

  private Long productId;
  private Integer quantity;
}
