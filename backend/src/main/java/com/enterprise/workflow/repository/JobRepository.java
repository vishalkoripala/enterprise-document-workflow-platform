package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Job;
import com.enterprise.workflow.model.JobStatus;

import java.util.List;
import java.util.Optional;

public interface JobRepository {
    Optional<Job> findById(Long id);
    List<Job> findAll();
    List<Job> findByStatus(JobStatus status);
    Job save(Job job);
    void deleteById(Long id);
}
