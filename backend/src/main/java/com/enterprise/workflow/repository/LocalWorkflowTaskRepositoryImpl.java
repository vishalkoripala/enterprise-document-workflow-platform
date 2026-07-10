package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.WorkflowTask;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
@Profile("default")
public class LocalWorkflowTaskRepositoryImpl implements WorkflowTaskRepository {

    private final List<WorkflowTask> tasks = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public WorkflowTask save(WorkflowTask task) {
        if (task.getId() == null) {
            task.setId(idGenerator.getAndIncrement());
            task.setCreatedAt(LocalDateTime.now());
            tasks.add(task);
        } else {
            tasks.removeIf(t -> t.getId().equals(task.getId()));
            tasks.add(task);
        }
        return task;
    }

    @Override
    public Optional<WorkflowTask> findById(Long id) {
        return tasks.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    @Override
    public List<WorkflowTask> findByAssignedToAndStatus(User user, String status) {
        return tasks.stream()
                .filter(t -> t.getAssignedTo() != null && t.getAssignedTo().getId().equals(user.getId()) && t.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkflowTask> findByAssignedTo(User user) {
        return tasks.stream()
                .filter(t -> t.getAssignedTo() != null && t.getAssignedTo().getId().equals(user.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkflowTask> findByJobApplicationId(Long jobApplicationId) {
        return tasks.stream()
                .filter(t -> t.getJobApplication() != null && t.getJobApplication().getId().equals(jobApplicationId))
                .collect(Collectors.toList());
    }
}
