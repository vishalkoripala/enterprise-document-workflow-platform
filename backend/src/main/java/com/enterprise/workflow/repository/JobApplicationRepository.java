package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.JobApplication;
import com.enterprise.workflow.model.User;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository {
    Optional<JobApplication> findById(Long id);
    List<JobApplication> findByJobId(Long jobId);
    List<JobApplication> findByCandidate(User candidate);
    JobApplication save(JobApplication application);
    List<JobApplication> findAll();
}
