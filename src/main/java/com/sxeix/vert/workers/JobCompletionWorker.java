package com.sxeix.vert.workers;

import com.sxeix.vert.repository.JobRepository;
import io.vertx.core.AbstractVerticle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JobCompletionWorker extends AbstractVerticle {

  private final Logger log = LogManager.getLogger(JobCompletionWorker.class);

  private final JobRepository jobRepository;

  public JobCompletionWorker(final JobRepository jobRepository) {
    this.jobRepository = jobRepository;
  }

  @Override
  public void start() {
    vertx.eventBus().consumer("job.complete", msg -> completeJob((Long) msg.body()));
  }

  private void completeJob(Long id) {
    log.info("---- job {} COMPLETION start ----", id);
    var job = jobRepository.findById(id).orElseThrow(() -> new IllegalStateException(String.format("Job not found: %s", id)));
    log.info("job with id {} and status {} is now in completion", job.getId(), job.getStatus());
    jobRepository.update(id, "completed");
    log.info("job with id {} finished {}", job.getId(), job.getStatus());
  }

}
