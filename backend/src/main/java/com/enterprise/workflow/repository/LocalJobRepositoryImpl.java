package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Job;
import com.enterprise.workflow.model.JobStatus;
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
public class LocalJobRepositoryImpl implements JobRepository {

    private final Map<Long, Job> storage = new ConcurrentHashMap<>();

    @Override
    public Optional<Job> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Job> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Job> findByStatus(JobStatus status) {
        return storage.values().stream()
                .filter(job -> status.equals(job.getStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public Job save(Job job) {
        if (job.getId() == null) {
            job.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            job.setCreatedAt(LocalDateTime.now());
        }
        job.setUpdatedAt(LocalDateTime.now());
        storage.put(job.getId(), job);
        return job;
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
