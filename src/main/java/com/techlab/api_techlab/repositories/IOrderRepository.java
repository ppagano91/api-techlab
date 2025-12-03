package com.techlab.api_techlab.repositories;

import com.techlab.api_techlab.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IOrderRepository extends JpaRepository<Order, Long> {
}
