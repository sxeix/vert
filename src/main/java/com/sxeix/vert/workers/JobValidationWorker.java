package com.sxeix.vert.workers;

import com.sxeix.vert.repository.JobRepository;
import io.vertx.circuitbreaker.CircuitBreaker;
import io.vertx.circuitbreaker.CircuitBreakerOptions;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.eventbus.Message;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JobValidationWorker extends AbstractVerticle {

  private final Logger log = LogManager.getLogger(JobValidationWorker.class);

  private final JobRepository jobRepository;

  public JobValidationWorker(final JobRepository jobRepository) {
    this.jobRepository = jobRepository;
  }

  @Override
  public void start() {

    CircuitBreaker breaker = CircuitBreaker.create(
      "validation-breaker",
      vertx,
      new CircuitBreakerOptions().setMaxFailures(5)
    );
    breaker.fallback(v -> "FALLBACK");
    vertx.eventBus().consumer("job.validate", msg -> {
        Long jobId = (Long) msg.body();
        breaker.execute(promise -> {
              try {
                validateJob(jobId);
              } catch (Exception e) {
                promise.fail(e);
                return;
              }
              promise.complete();
            }
          ).onSuccess(v -> {
              if ("FALLBACK".equals(v)) {
                log.info("FALLBACK circuit breaker hit");
                vertx.eventBus().send("job.validate.deferred", jobId);
              } else {
                log.info("Triggering processing of job {}", jobId);
                vertx.eventBus().send("job.process", jobId);
              }
            }
          )
          .onFailure(err -> {
              log.error("Validation failed for job {}", jobId);
              log.error(err);
              vertx.eventBus().send("job.validate.failed", jobId);
            }
          );
      }
    );
    vertx.eventBus().consumer("job.validate.deferred", this::deferredJob);
    vertx.eventBus().consumer("job.validate.failed", this::failedJob);
  }

  private void deferredJob(Message<Long> msg) {
    log.info("Job {} moving into deferred state", msg.body());
    jobRepository.update(msg.body(), "validation_deferred");
  }

  private void failedJob(Message<Long> msg) {
    log.info("Job {} moving into failed state", msg.body());
    jobRepository.update(msg.body(), "validation_error");
  }

  private void validateJob(Long id) {
    log.info("---- job {} VALIDATION start ----", id);
    try {
      var job = jobRepository.findById(id).orElseThrow(() -> new IllegalStateException(String.format("Job not found: %s", id)));
      log.info("job with id {} and status {} is now in validation", job.getId(), job.getStatus());
      jobRepository.update(id, "validation");
      Thread.sleep(5000); // pretend to do long operation
      log.info("job with id {} finished {}", job.getId(), job.getStatus());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Validation interrupted", e);
    }
  }

}
