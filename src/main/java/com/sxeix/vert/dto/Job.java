package com.sxeix.vert.dto;

public class Job {

  public Job(Long id, String status) {
    this.id = id;
    this.status = status;
  }

  private final Long id;
  private String status;

  public Long getId() {
    return id;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }
}
