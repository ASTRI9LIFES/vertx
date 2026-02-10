package com.djl.orderapi.vertx_order_api;

import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@ExtendWith(VertxExtension.class)
public class OrderIntegrationTest {

  private WebClient webClient;

  @BeforeEach
  void setUp(Vertx vertx, VertxTestContext testContext) {
    webClient = WebClient.create(vertx);
    vertx.deployVerticle(new MainVerticle())
      .onComplete(testContext.succeeding(id -> testContext.completeNow()));
  }

  @Test
  void testCreateOrder(Vertx vertx, VertxTestContext testContext) { //happy scenario
    JsonObject body = new JsonObject()
      .put("customerId", "c-123")
      .put("items", new JsonArray().add(new JsonObject().put("sku", "A1").put("qty", 2)));

    webClient.post(8888, "localhost", "/orders")
      .sendJsonObject(body)
      .onComplete(testContext.succeeding(bufferHttpResponse -> {
        assertEquals(201, bufferHttpResponse.statusCode());
        JsonObject json = bufferHttpResponse.bodyAsJsonObject();
        assertNotNull(json.getString("id"));
        assertEquals("CREATED", json.getString("status"));
        testContext.completeNow();
      }));
  }

  @Test
  void testCreateOrderFail(Vertx vertx, VertxTestContext testContext) {
    JsonObject body = new JsonObject()
      .put("items", new JsonArray()); //created order with no customerId which is required and item list is empty

    webClient.post(8888, "localhost", "/orders")
      .sendJsonObject(body)
      .onComplete(testContext.succeeding(bufferHttpResponse -> {
        assertEquals(400, bufferHttpResponse.statusCode());
        testContext.completeNow();
      }));
  }


}
