package com.sxeix.vert.repository;

import com.sxeix.vert.dto.Job;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class JobRepository {

  private final Logger log = LogManager.getLogger(JobRepository.class);

  private final Map<Long, Job> store = new ConcurrentHashMap<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  public Job createNew() {
    var id = idGenerator.getAndIncrement();
    var job = new Job(id, "started");
    log.info("job {} started", id);
    store.put(id, job);
    return job;
  }

  public void update(Long id, String status) {
    log.info("job {} moved to state {}", id, status);
    store.get(id).setStatus(status);
  }

  public Optional<Job> findById(Long id) {
    return Optional.ofNullable(store.get(id));
  }

  public List<Job> findAll() {
    return new ArrayList<>(store.values());
  }

  public boolean existsById(Long id) {
    return store.containsKey(id);
  }

  public void deleteById(Long id) {
    store.remove(id);
  }

  public void deleteAll() {
    store.clear();
  }

  public long count() {
    return store.size();
  }

}
