package com.djl.orderapi.vertx_order_api.repositories;

import com.djl.orderapi.vertx_order_api.models.Order;
import io.vertx.core.Future;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Future<Order> createOrder(Order order);

    Future<Optional<Order>> findById(String id);

    Future<List<Order>> getFilteredOrders(String status, String customerId, int limit);

    Future<Order> updateStatus(String id, String newStatus);
  }
