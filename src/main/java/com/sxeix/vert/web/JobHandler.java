package com.sxeix.vert.web;

import com.sxeix.vert.repository.JobRepository;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;

public class JobHandler {

  private final Vertx vertx;
  private final JobRepository jobRepository;

  public JobHandler(final Vertx vertx, final JobRepository jobRepository) {
    this.vertx = vertx;
    this.jobRepository = jobRepository;
  }

  public void startJob(final RoutingContext routingContext) {

    var job = jobRepository.createNew();

    vertx.eventBus().send("job.validate", job.getId());

    JsonObject response = new JsonObject();

    response.put("id", job.getId());
    response.put("status", job.getStatus());

    routingContext.response()
      .setStatusCode(200)
      .putHeader("content-type", "application/json")
      .end(response.encode());
  }

}
