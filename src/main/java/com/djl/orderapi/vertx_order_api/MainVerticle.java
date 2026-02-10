package com.djl.orderapi.vertx_order_api;

import com.djl.orderapi.vertx_order_api.controllers.OrderController;
import com.djl.orderapi.vertx_order_api.models.Item;
import com.djl.orderapi.vertx_order_api.models.Order;
import com.djl.orderapi.vertx_order_api.repositories.InMemoryOrderRepository;
import com.djl.orderapi.vertx_order_api.repositories.OrderRepository;
import com.djl.orderapi.vertx_order_api.responses.OrderResponse;
import com.djl.orderapi.vertx_order_api.services.OrderService;
import com.djl.orderapi.vertx_order_api.services.PriceService;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.VerticleBase;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MainVerticle extends VerticleBase {

  @Override
  public Future<?> start() {

    OrderRepository orderRepository = new InMemoryOrderRepository();
    PriceService priceService = new PriceService(vertx);
    OrderService orderService = new OrderService(vertx, orderRepository, priceService);
    OrderController orderController = new OrderController(orderService);

    Router router = Router.router(vertx);
    //enable BodyAsJson parsing
    router.route().handler(BodyHandler.create());

    router.post("/orders").handler(orderController::createOrder);
    router.get("/orders").handler(orderController::getFilteredOrders);
    router.get("/orders/:id").handler(orderController::getOrder);
    router.post("/orders/:id/confirm").handler(orderController::confirmOrder);
    router.get("/orders/:id").handler(orderController::getOrder);
    router.post("/orders/:id/process").handler(orderController::processOrder);

    router.route().failureHandler(routingContext -> {
      Throwable failure = routingContext.failure();
      int statusCode = routingContext.statusCode();

      if (failure != null) {
        String message = failure.getMessage();
        if ("NOT_FOUND".equals(message)) {
          statusCode = 404;
        } else if ("ALREADY_CONFIRMED".equals(message) || "NOT_CONFIRMED".equals(message)) {
          statusCode = 409;
        } else {
          statusCode = 500;
        }
        routingContext.response()
          .setStatusCode(statusCode)
          .putHeader("content-type", "application/json")
          .end(new JsonObject().put("error", message).encode());

      } else {
        routingContext.response()
          .setStatusCode(statusCode > 0 ? statusCode : 500)
          .putHeader("content-type", "application/json")
          .end(new JsonObject().put("error", "Unknown error").encode());
      }
    });

    return vertx.createHttpServer()
                .requestHandler(router)
                .listen(8888)
                .onSuccess(httpServer -> System.out.println("Server started on port 8888"))
                .mapEmpty();
  }

}
