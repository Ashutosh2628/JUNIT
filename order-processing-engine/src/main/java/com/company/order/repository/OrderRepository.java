package com.company.order.repository;

import com.company.order.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Optional<Order> findById(Long orderId);

    List<Order> findByCustomerId(Long customerId);

    Order save(Order order);
}
