package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.WorkflowTask;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.dynamo.WorkflowTaskDynamo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Profile("aws")
public class AwsWorkflowTaskRepositoryImpl implements WorkflowTaskRepository {

    private final DynamoDbTable<WorkflowTaskDynamo> table;
    private final UserRepository userRepository;
    private final JobApplicationRepository applicationRepository;
    public AwsWorkflowTaskRepositoryImpl(DynamoDbEnhancedClient enhancedClient, UserRepository userRepository, JobApplicationRepository applicationRepository) {
        this.table = enhancedClient.table("WorkflowTasks", TableSchema.fromBean(WorkflowTaskDynamo.class));
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        try {
            this.table.createTable();
        } catch (Exception e) {
            // Table already exists or could not be created
        }
    }

    @Override
    public WorkflowTask save(WorkflowTask task) {
        WorkflowTaskDynamo dynamo = mapToDynamo(task);
        if (dynamo.getId() == null) {
            dynamo.setId(java.util.concurrent.ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            dynamo.setCreatedAt(LocalDateTime.now().toString());
        }
        table.putItem(dynamo);
        return mapToWorkflowTask(dynamo);
    }

    @Override
    public Optional<WorkflowTask> findById(Long id) {
        WorkflowTaskDynamo dynamo = table.getItem(r -> r.key(k -> k.partitionValue(id)));
        return Optional.ofNullable(dynamo).map(this::mapToWorkflowTask);
    }

    @Override
    public List<WorkflowTask> findByAssignedToAndStatus(User user, String status) {
        return table.scan().items().stream()
                .filter(d -> user.getEmail().equals(d.getAssignedToEmail()) && status.equals(d.getStatus()))
                .map(d -> {
                    try {
                        return mapToWorkflowTask(d);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkflowTask> findByAssignedTo(User user) {
        return table.scan().items().stream()
                .filter(d -> user.getEmail().equals(d.getAssignedToEmail()))
                .map(d -> {
                    try {
                        return mapToWorkflowTask(d);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkflowTask> findByJobApplicationId(Long jobApplicationId) {
        return table.scan().items().stream()
                .filter(d -> jobApplicationId.equals(d.getJobApplicationId()))
                .map(d -> {
                    try {
                        return mapToWorkflowTask(d);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }

    private WorkflowTask mapToWorkflowTask(WorkflowTaskDynamo dynamo) {
        WorkflowTask task = new WorkflowTask();
        task.setId(dynamo.getId());
        task.setType(dynamo.getType());
        task.setStatus(dynamo.getStatus());
        if (dynamo.getAssignedToEmail() != null) {
            task.setAssignedTo(userRepository.findByEmail(dynamo.getAssignedToEmail()).orElse(null));
        }
        if (dynamo.getJobApplicationId() != null) {
            task.setJobApplication(applicationRepository.findById(dynamo.getJobApplicationId()).orElse(null));
        }
        if (dynamo.getCreatedAt() != null) task.setCreatedAt(LocalDateTime.parse(dynamo.getCreatedAt()));
        if (dynamo.getCompletedAt() != null) task.setCompletedAt(LocalDateTime.parse(dynamo.getCompletedAt()));
        return task;
    }

    private WorkflowTaskDynamo mapToDynamo(WorkflowTask task) {
        WorkflowTaskDynamo dynamo = new WorkflowTaskDynamo();
        dynamo.setId(task.getId());
        dynamo.setType(task.getType());
        dynamo.setStatus(task.getStatus());
        if (task.getAssignedTo() != null) {
            dynamo.setAssignedToEmail(task.getAssignedTo().getEmail());
        }
        if (task.getJobApplication() != null) {
            dynamo.setJobApplicationId(task.getJobApplication().getId());
        }
        if (task.getCreatedAt() != null) dynamo.setCreatedAt(task.getCreatedAt().toString());
        if (task.getCompletedAt() != null) dynamo.setCompletedAt(task.getCompletedAt().toString());
        return dynamo;
    }
}
