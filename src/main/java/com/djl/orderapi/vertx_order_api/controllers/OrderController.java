package com.djl.orderapi.vertx_order_api.controllers;

import com.djl.orderapi.vertx_order_api.models.Item;
import com.djl.orderapi.vertx_order_api.models.Order;
import com.djl.orderapi.vertx_order_api.responses.OrderResponse;
import com.djl.orderapi.vertx_order_api.services.OrderService;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

import java.util.ArrayList;
import java.util.List;

public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  public void createOrder(RoutingContext routingContext) {
    Order order = routingContext.body().asJsonObject().mapTo(Order.class);

    List<String> errors = validate(order);
    if (!errors.isEmpty()) {
      routingContext.response()
        .setStatusCode(400)
        .putHeader("content-type", "application/json")
        .end(new JsonObject().put("validationFailed", new JsonArray(errors)).encode());
      return;
    }

    orderService.createOrder(order)
      .onSuccess(savedOrder -> {
        OrderResponse orderResponse = new OrderResponse(savedOrder.getId(), savedOrder.getStatus(), savedOrder.getTotal());

        routingContext.response()
          .setStatusCode(201)
          .putHeader("content-type", "application/json")
          .end(JsonObject.mapFrom(orderResponse).encode());
      })
      .onFailure(routingContext::fail);
  }

  public void getOrder(RoutingContext routingContext) {
    String id = routingContext.pathParam("id");

    orderService.getOrder(id)
      .onSuccess(order -> {
        if (order.isEmpty()) {
          routingContext.response()
            .setStatusCode(404)
            .putHeader("content-type", "application/json")
            .end(new JsonObject().put("error", "Order not found").encode());
          return;
        }
        routingContext.response()
          .setStatusCode(200)
          .putHeader("content-type", "application/json")
          .end(JsonObject.mapFrom(order.get()).encode());
      })
      .onFailure(routingContext::fail);
  }

  public void getFilteredOrders(RoutingContext routingContext) {
    String status = routingContext.queryParam("status").isEmpty() ? null : routingContext.queryParam("status").get(0);
    String customerId = routingContext.queryParam("customerId").isEmpty() ? null : routingContext.queryParam("customerId").get(0);
    int limit = 20;
    if (!routingContext.queryParam("limit").isEmpty()) {
      limit = Integer.parseInt(routingContext.queryParam("limit").get(0));
    }
    if (limit > 100) {
      limit = 100;
    }

    orderService.getFilteredOrders(status, customerId, limit)
      .onSuccess(orders -> {
        routingContext.response()
          .setStatusCode(200)
          .putHeader("content-type", "application/json")
          .end(new JsonArray(orders).encode());
      })
      .onFailure(routingContext::fail);
  }

  public void confirmOrder(RoutingContext routingContext) {
    String id = routingContext.pathParam("id");
    orderService.confirmOrder(id)
      .onSuccess(order -> {
        routingContext.response()
          .setStatusCode(200)
          .putHeader("content-type", "application/json")
          .end(JsonObject.mapFrom(order).encode());
      })
      .onFailure(routingContext::fail); //whole logic for err moved to MainVerticle
  }

  public void processOrder(RoutingContext routingContext) {
    String id = routingContext.pathParam("id");

    orderService.processOrder(id)
      .onSuccess(order -> {
        routingContext.response()
          .setStatusCode(200)
          .putHeader("content-type", "application/json")
          .end(JsonObject.mapFrom(order).encode());
      })
      .onFailure(routingContext::fail);
  }

  private List<String> validate(Order order) {
    List<String> errors = new ArrayList<>();

    if (order.getCustomerId() == null || order.getCustomerId().isEmpty()) {
      errors.add("Customer ID is required!");
    }
    if (order.getItems() == null || order.getItems().isEmpty()) {
      errors.add("Item list cannot be empty!");
      for (Item item : order.getItems()) {
        if (item.getSku() == null || item.getSku().isEmpty()) {
          errors.add("Item sky cannot be empty!");
        }
        if (item.getQty() <= 0) {
          errors.add("Item qty must be greater than 0!");
        }
      }
    }
    return errors;
  }

}
