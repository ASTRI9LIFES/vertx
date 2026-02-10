package com.djl.orderapi.vertx_order_api.services;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class PriceService {

  private final Vertx vertx;
  private final Map<String, BigDecimal> prices = new HashMap<>();

  public PriceService(Vertx vertx) {
    this.vertx = vertx;

    prices.put("A1", BigDecimal.valueOf(10.00));
    prices.put("B7", BigDecimal.valueOf(20.00));
    prices.put("C3", BigDecimal.valueOf(30.00));
  }

  public Future<BigDecimal> getPrice(String sku) {
    Promise<BigDecimal> promise = Promise.promise();

    vertx.setTimer(100, id -> {
      BigDecimal price = prices.get(sku);
      if (price != null) {
        promise.complete(price);
      } else {
        promise.fail("Price not found for sku: " + sku);
      }
    });
    return promise.future();
  }
}
