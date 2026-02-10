package com.djl.orderapi.vertx_order_api.models;

import java.math.BigDecimal;
import java.util.List;

public class Order {

  private String id;
  private String customerId;
  private String status;
  private BigDecimal total;
  private List<Item> items;

  public Order() {
  }

  public Order(String id, String customerId, String status, BigDecimal total, List<Item> items) {
    this.id = id;
    this.customerId = customerId;
    this.status = status;
    this.total = total;
    this.items = items;
  }

  public String getCustomerId() {
    return customerId;
  }

  public void setCustomerId(String customerId) {
    this.customerId = customerId;
  }

  public List<Item> getItems() {
    return items;
  }

  public void setItems(List<Item> items) {
    this.items = items;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public void setTotal(BigDecimal total) {
    this.total = total;
  }
}
