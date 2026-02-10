package com.djl.orderapi.vertx_order_api.services;

import com.djl.orderapi.vertx_order_api.models.Item;
import com.djl.orderapi.vertx_order_api.models.Order;
import com.djl.orderapi.vertx_order_api.repositories.OrderRepository;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderService {

  private final Vertx vertx;
  private final OrderRepository repository;
  private final PriceService priceService;

  public OrderService(Vertx vertx, OrderRepository repository, PriceService priceService) {
    this.vertx = vertx;
    this.repository = repository;
    this.priceService = priceService;
  }

  public Future<Order> createOrder(Order order) {
    return calculateTotal(order)
      .compose(total -> {
        order.setTotal(total);
        return repository.createOrder(order);
      });
  }

  //future + optional - checking if exists and if it is
  //arrived success.
  public Future<Optional<Order>> getOrder(String id) {
    return repository.findById(id);
  }

  public Future<List<Order>> getFilteredOrders(String status, String customerId, int limit) {
    return repository.getFilteredOrders(status, customerId, limit);
  }

  public Future<Order> confirmOrder(String id) {
    return repository.findById(id)
      .compose(optional -> {
        if (optional.isEmpty()) {
          return Future.failedFuture("NOT_FOUND");
        }
        Order order = optional.get();
        if ("CONFIRMED".equals(order.getStatus())) {
          return Future.failedFuture("ALREADY_CONFIRMED");
        }
        return repository.updateStatus(id, "CONFIRMED");
      });
  }

  private Future<BigDecimal> calculateTotal(Order order) {
    List<Future<BigDecimal>> futureTotals = new ArrayList<>();

    for (Item item: order.getItems()) {
      Future<BigDecimal> priceFuture = priceService.getPrice(item.getSku());
      BigDecimal qty = BigDecimal.valueOf(item.getQty());
      Future<BigDecimal> itemTotal = priceFuture.map(price -> {
        return price.multiply(qty);
      });
      futureTotals.add(itemTotal);
    }
    return Future.all(futureTotals).map(result -> {
      BigDecimal total = BigDecimal.ZERO;
      for (Future<BigDecimal> future : futureTotals) {
        total = total.add(future.result());
      }
      return total;
    });
  }

  public Future<Order> processOrder(String id) {
    return repository.findById(id)
      .compose(optional -> {
        if (optional.isEmpty()) {
          return Future.failedFuture("NOT_FOUND");
        }
        Order order = optional.get();
        if (!"CONFIRMED".equals(order.getStatus())) {
          return Future.failedFuture("NOT_CONFIRMED");
        }
        return Future.all(reserveInventory(), authorizePayment())
          .compose(v -> repository.updateStatus(id, "PROCESSED"));
      });
  }

  private Future<Void> reserveInventory() {
    Promise<Void> promise = Promise.promise();
    vertx.setTimer(200, id -> {
      promise.complete();
    });
    return promise.future();
  }

  private Future<Void> authorizePayment() {
    Promise<Void> promise = Promise.promise();
    vertx.setTimer(300, id -> {
      promise.complete();
    });
    return promise.future();
  }

}
