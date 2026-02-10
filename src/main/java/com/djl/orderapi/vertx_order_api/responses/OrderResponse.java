package com.djl.orderapi.vertx_order_api.responses;

import java.math.BigDecimal;

public class OrderResponse {

  private String id;
  private String status;
  private BigDecimal total;

  public OrderResponse() {
  }

  public OrderResponse(String id, String status, BigDecimal total) {
    this.id = id;
    this.status = status;
    this.total = total;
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
