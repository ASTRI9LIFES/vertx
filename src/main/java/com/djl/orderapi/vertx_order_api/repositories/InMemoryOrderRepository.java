package com.djl.orderapi.vertx_order_api.repositories;

import com.djl.orderapi.vertx_order_api.models.Order;
import io.vertx.core.Future;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {

  private final Map<String, Order> orders = new ConcurrentHashMap<>();

  public Future<Order> createOrder(Order order) {
    order.setId(UUID.randomUUID().toString());
    order.setStatus("CREATED");
    orders.put(order.getId(), order);

    return Future.succeededFuture(order);
  }

  public Future<Optional<Order>> findById(String id) {
    Order order = orders.get(id);
    return  Future.succeededFuture(Optional.ofNullable(order));
  }

  public Future<List<Order>> getFilteredOrders(String status, String customerId, int limit) {
    List<Order> filteredOrders = new ArrayList<>();

    for (Order order : orders.values()) {
      if (status != null && !status.equals(order.getStatus())) {
        continue;
      }
      if (customerId != null && !customerId.equals(order.getCustomerId())) {
        continue;
      }
      filteredOrders.add(order);
      if (filteredOrders.size() >= limit) {
        break;
      }
    }
    return  Future.succeededFuture(filteredOrders);
  }

  public Future<Order> updateStatus(String id, String newStatus) {
    Order order = orders.get(id);
    if (order == null) {
      return Future.failedFuture("Order not found");
    }
    order.setStatus(newStatus);
    return Future.succeededFuture(order);
  }
}
