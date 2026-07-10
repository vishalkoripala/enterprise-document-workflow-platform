package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.JobApplication;
import com.enterprise.workflow.model.User;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Repository
@Profile("default")
public class LocalJobApplicationRepositoryImpl implements JobApplicationRepository {

    private final Map<Long, JobApplication> storage = new ConcurrentHashMap<>();

    @Override
    public Optional<JobApplication> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<JobApplication> findByJobId(Long jobId) {
        return storage.values().stream()
                .filter(app -> jobId.equals(app.getJobId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<JobApplication> findByCandidate(User candidate) {
        return storage.values().stream()
                .filter(app -> app.getCandidate() != null && candidate.getEmail().equals(app.getCandidate().getEmail()))
                .collect(Collectors.toList());
    }

    @Override
    public List<JobApplication> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public JobApplication save(JobApplication application) {
        if (application.getId() == null) {
            application.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            application.setAppliedAt(LocalDateTime.now());
        }
        application.setUpdatedAt(LocalDateTime.now());
        storage.put(application.getId(), application);
        return application;
    }
}
