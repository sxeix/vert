package com.sxeix.vert.web;

import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class HealthCheckHandler {

  public void isHealthy(final RoutingContext routingContext) {
    JsonObject response = new JsonObject();

    response.put("status", "eds is running");

    routingContext.response()
      .setStatusCode(200)
      .putHeader("content-type", "application/json")
      .end(response.encode());
  }

}
