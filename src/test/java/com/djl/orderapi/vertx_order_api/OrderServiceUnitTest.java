package com.djl.orderapi.vertx_order_api;

import com.djl.orderapi.vertx_order_api.models.Item;
import com.djl.orderapi.vertx_order_api.models.Order;
import com.djl.orderapi.vertx_order_api.repositories.OrderRepository;
import com.djl.orderapi.vertx_order_api.services.OrderService;
import com.djl.orderapi.vertx_order_api.services.PriceService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(VertxExtension.class)
public class OrderServiceUnitTest {

  private OrderRepository repository;
  private PriceService priceService;
  private OrderService orderService;

  @BeforeEach
  void setUp(Vertx vertx) {
    repository = mock(OrderRepository.class);
    priceService = mock(PriceService.class);
    orderService = new OrderService(vertx, repository, priceService);
  }

  @Test
  void testGetOrderNotFound(VertxTestContext testContext) {
    when(repository.findById("abc"))
      .thenReturn(Future.succeededFuture(Optional.empty()));

    orderService.getOrder("abc")
      .onComplete(testContext.succeeding(result -> {
        assertTrue(result.isEmpty());
        testContext.completeNow();
      }));
  }

  @Test
  void testConfirmOrderNotFound(VertxTestContext testContext) {
    when(repository.findById("xyz"))
      .thenReturn(Future.succeededFuture(Optional.empty()));

    orderService.confirmOrder("xyz")
      .onComplete(testContext.failing(err -> {
        assertEquals("NOT_FOUND", err.getMessage());
        testContext.completeNow();
      }));
  }

}
