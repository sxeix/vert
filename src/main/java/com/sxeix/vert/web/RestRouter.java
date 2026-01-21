package com.sxeix.vert.web;

import com.sxeix.vert.repository.JobRepository;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;

public class RestRouter {

  public static Router create(final Vertx vertx, final JobRepository jobRepository) {

    var router = Router.router(vertx);

    router.route().handler(BodyHandler.create());
    router.route().consumes("application/json").produces("application/json");

    var healthCheckHandler = new HealthCheckHandler();
    var jobHandler = new JobHandler(vertx, jobRepository);

    router.get("/health-check").handler(healthCheckHandler::isHealthy);
    router.get("/job/start").handler(jobHandler::startJob);

    return router;
  }

}
