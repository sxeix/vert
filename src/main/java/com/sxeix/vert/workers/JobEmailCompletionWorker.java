package com.sxeix.vert.workers;

import io.vertx.core.AbstractVerticle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JobEmailCompletionWorker extends AbstractVerticle {

  private final Logger log = LogManager.getLogger(JobEmailCompletionWorker.class);

  public JobEmailCompletionWorker() {
    // do nothing
  }

  @Override
  public void start() {
    vertx.eventBus().consumer("job.complete", msg -> completeJob((Long) msg.body()));
  }

  private void completeJob(Long id) {
    log.info("Email being sent for job {}", id);
  }

}
