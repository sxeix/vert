package com.sxeix.vert;

import com.sxeix.vert.repository.JobRepository;
import com.sxeix.vert.web.RestRouter;
import com.sxeix.vert.workers.JobCompletionWorker;
import com.sxeix.vert.workers.JobEmailCompletionWorker;
import com.sxeix.vert.workers.JobProcessorWorker;
import com.sxeix.vert.workers.JobValidationWorker;
import io.vertx.core.*;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.ext.web.Router;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MainVerticle extends AbstractVerticle {

  private final Logger log = LogManager.getLogger(MainVerticle.class);

  private static final int DEFAULT_HTTP_PORT = 8888;

  @Override
  public void start(Promise<Void> startPromise) {

    JobRepository jobRepository = new JobRepository();

    DeploymentOptions options = new DeploymentOptions()
      .setThreadingModel(ThreadingModel.WORKER)
      .setWorkerPoolSize(30);
    vertx.deployVerticle(new JobValidationWorker(jobRepository), options);
    vertx.deployVerticle(new JobProcessorWorker(jobRepository), options);
    vertx.deployVerticle(new JobCompletionWorker(jobRepository), options);
    vertx.deployVerticle(new JobEmailCompletionWorker(), options);


    setupHttpServer(jobRepository)
      .onSuccess(server -> {
        log.info("HTTP server running on port {}", DEFAULT_HTTP_PORT);
        startPromise.complete();
      })
      .onFailure(cause -> {
        log.error("Failed to start HTTP server: {}", cause.getMessage(), cause);
        startPromise.fail(cause);
      });
  }

  private Future<HttpServer> setupHttpServer(final JobRepository jobRepository) {

    Router router = RestRouter.create(vertx, jobRepository);

    HttpServerOptions options = new HttpServerOptions()
      .setHost("0.0.0.0")
      .setPort(DEFAULT_HTTP_PORT);

    return vertx.createHttpServer(options)
      .requestHandler(router)
      .listen();
  }
}
