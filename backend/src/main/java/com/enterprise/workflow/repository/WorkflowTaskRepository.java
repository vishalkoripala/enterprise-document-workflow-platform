package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.WorkflowTask;

import java.util.List;
import java.util.Optional;

public interface WorkflowTaskRepository {
    WorkflowTask save(WorkflowTask task);
    Optional<WorkflowTask> findById(Long id);
    List<WorkflowTask> findByAssignedToAndStatus(User user, String status);
    List<WorkflowTask> findByAssignedTo(User user);
    List<WorkflowTask> findByJobApplicationId(Long jobApplicationId);
}
