package com.sxeix.vert.workers;

import com.sxeix.vert.repository.JobRepository;
import io.vertx.circuitbreaker.CircuitBreaker;
import io.vertx.circuitbreaker.CircuitBreakerOptions;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.eventbus.Message;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JobProcessorWorker extends AbstractVerticle {

  private final Logger log = LogManager.getLogger(JobProcessorWorker.class);

  private final JobRepository jobRepository;

  public JobProcessorWorker(final JobRepository jobRepository) {
    this.jobRepository = jobRepository;
  }

  @Override
  public void start() {

    CircuitBreaker breaker = CircuitBreaker.create(
      "processor-breaker",
      vertx,
      new CircuitBreakerOptions().setMaxFailures(5)
    );
    vertx.eventBus().consumer("job.process", msg -> {
        Long jobId = (Long) msg.body();
        breaker.execute(promise -> {
              try {
                processJob(jobId);
              } catch (Exception e) {
                promise.fail(e);
                return;
              }
              promise.complete();
            }
          ).onSuccess(v -> {
              if ("FALLBACK".equals(v)) {
                log.info("FALLBACK circuit breaker hit");
                vertx.eventBus().send("job.process.failed", jobId);
              } else {
                log.info("Triggering processing of job {}", jobId);
                vertx.eventBus().publish("job.complete", jobId);
              }
            }
          )
          .onFailure(err -> {
              log.error("Processing failed for job {}", jobId);
              log.error(err);
              vertx.eventBus().send("job.process.failed", jobId);
            }
          );
      }
    );
    vertx.eventBus().consumer("job.process.failed", this::failed);
  }

  private void failed(Message<Long> msg) {
    log.info("Job {} moving into failed state", msg.body());
    jobRepository.update(msg.body(), "processing_failed");
  }

  private void processJob(Long id) {
    log.info("---- job {} PROCESSING start ----", id);
    try {
      var job = jobRepository.findById(id).orElseThrow(() -> new IllegalStateException(String.format("Job not found: %s", id)));
      log.info("job with id {} and status {} is now in processing", job.getId(), job.getStatus());
      jobRepository.update(id, "processing");
      Thread.sleep(5000); // pretend to do long operation
      log.info("job with id {} finished {}", job.getId(), job.getStatus());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Processing interrupted", e);
    }
  }

}
