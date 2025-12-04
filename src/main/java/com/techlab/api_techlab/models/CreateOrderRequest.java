package com.techlab.api_techlab.models;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderRequest {

  private List<OrderItemRequest> items = new ArrayList<>();
}
