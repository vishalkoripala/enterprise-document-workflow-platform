package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Job;
import com.enterprise.workflow.model.JobStatus;
import com.enterprise.workflow.model.dynamo.JobDynamo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Repository
@Profile("aws")
public class AwsJobRepositoryImpl implements JobRepository {

    private final DynamoDbTable<JobDynamo> table;

    public AwsJobRepositoryImpl(DynamoDbEnhancedClient enhancedClient) {
        this.table = enhancedClient.table("Jobs", TableSchema.fromBean(JobDynamo.class));
        try {
            this.table.createTable();
        } catch (Exception e) {
            // Table already exists or could not be created
        }
    }

    private Job mapToJob(JobDynamo dynamo) {
        if (dynamo == null) return null;
        Job job = new Job();
        job.setId(dynamo.getId());
        job.setTitle(dynamo.getTitle());
        job.setDepartment(dynamo.getDepartment());
        job.setEmploymentType(dynamo.getEmploymentType());
        job.setExperienceRequired(dynamo.getExperienceRequired());
        job.setLocation(dynamo.getLocation());
        job.setSalaryRange(dynamo.getSalaryRange());
        job.setRequiredSkills(dynamo.getRequiredSkills());
        job.setPreferredSkills(dynamo.getPreferredSkills());
        job.setDescription(dynamo.getDescription());
        job.setResponsibilities(dynamo.getResponsibilities());
        job.setHrContactNumber(dynamo.getHrContactNumber());
        job.setHrEmail(dynamo.getHrEmail());
        job.setInterviewTime(dynamo.getInterviewTime());
        if (dynamo.getStatus() != null) {
            job.setStatus(JobStatus.valueOf(dynamo.getStatus()));
        }
        if (dynamo.getCreatedAt() != null) {
            job.setCreatedAt(LocalDateTime.parse(dynamo.getCreatedAt()));
        }
        if (dynamo.getUpdatedAt() != null) {
            job.setUpdatedAt(LocalDateTime.parse(dynamo.getUpdatedAt()));
        }
        return job;
    }

    private JobDynamo mapToDynamo(Job job) {
        if (job == null) return null;
        JobDynamo dynamo = new JobDynamo();
        dynamo.setId(job.getId());
        dynamo.setTitle(job.getTitle());
        dynamo.setDepartment(job.getDepartment());
        dynamo.setEmploymentType(job.getEmploymentType());
        dynamo.setExperienceRequired(job.getExperienceRequired());
        dynamo.setLocation(job.getLocation());
        dynamo.setSalaryRange(job.getSalaryRange());
        dynamo.setRequiredSkills(job.getRequiredSkills());
        dynamo.setPreferredSkills(job.getPreferredSkills());
        dynamo.setDescription(job.getDescription());
        dynamo.setResponsibilities(job.getResponsibilities());
        dynamo.setHrContactNumber(job.getHrContactNumber());
        dynamo.setHrEmail(job.getHrEmail());
        dynamo.setInterviewTime(job.getInterviewTime());
        if (job.getStatus() != null) {
            dynamo.setStatus(job.getStatus().name());
        }
        if (job.getCreatedAt() != null) {
            dynamo.setCreatedAt(job.getCreatedAt().toString());
        }
        if (job.getUpdatedAt() != null) {
            dynamo.setUpdatedAt(job.getUpdatedAt().toString());
        }
        return dynamo;
    }

    @Override
    public Optional<Job> findById(Long id) {
        try {
            JobDynamo dynamo = table.getItem(Key.builder().partitionValue(id).build());
            return Optional.ofNullable(mapToJob(dynamo));
        } catch (Exception e) {
            System.err.println("Error finding job by id from DynamoDB: " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<Job> findAll() {
        List<Job> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                try {
                    list.add(mapToJob(item));
                } catch (Exception ex) {
                    System.err.println("Skipping bad job: " + ex.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Error scanning all jobs from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Job> findByStatus(JobStatus status) {
        List<Job> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                if (status.name().equals(item.getStatus())) {
                    list.add(mapToJob(item));
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing jobs by status from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Job save(Job job) {
        if (job.getId() == null) {
            job.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            job.setCreatedAt(LocalDateTime.now());
        }
        job.setUpdatedAt(LocalDateTime.now());
        JobDynamo dynamo = mapToDynamo(job);
        try {
            table.putItem(dynamo);
        } catch (Exception e) {
            System.err.println("Error saving job to DynamoDB: " + e.getMessage());
        }
        return job;
    }

    @Override
    public void deleteById(Long id) {
        try {
            table.deleteItem(Key.builder().partitionValue(id).build());
        } catch (Exception e) {
            System.err.println("Error deleting job from DynamoDB: " + e.getMessage());
        }
    }
}
