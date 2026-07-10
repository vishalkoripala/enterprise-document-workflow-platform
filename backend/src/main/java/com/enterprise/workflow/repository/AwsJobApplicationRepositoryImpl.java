package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.JobApplication;
import com.enterprise.workflow.model.JobApplicationStatus;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.dynamo.JobApplicationDynamo;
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
public class AwsJobApplicationRepositoryImpl implements JobApplicationRepository {

    private final DynamoDbTable<JobApplicationDynamo> table;
    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;

    public AwsJobApplicationRepositoryImpl(DynamoDbEnhancedClient enhancedClient, UserRepository userRepository, DocumentRepository documentRepository) {
        this.table = enhancedClient.table("JobApplications", TableSchema.fromBean(JobApplicationDynamo.class));
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
        try {
            this.table.createTable();
        } catch (Exception e) {
            // Table already exists or could not be created
        }
    }

    private JobApplication mapToJobApplication(JobApplicationDynamo dynamo) {
        if (dynamo == null) return null;
        JobApplication app = new JobApplication();
        app.setId(dynamo.getId());
        app.setJobId(dynamo.getJobId());
        
        if (dynamo.getStatus() != null) {
            app.setStatus(JobApplicationStatus.valueOf(dynamo.getStatus()));
        }
        app.setMatchScore(dynamo.getMatchScore());
        app.setCandidateScore(dynamo.getCandidateScore());
        app.setAiAnalysisJson(dynamo.getAiAnalysisJson());
        app.setRecruiterComments(dynamo.getRecruiterComments());
        app.setHrDecision(dynamo.getHrDecision());
        app.setInterviewDate(dynamo.getInterviewDate());
        app.setInterviewTime(dynamo.getInterviewTime());
        app.setInterviewLink(dynamo.getInterviewLink());
        app.setInterviewFeedback(dynamo.getInterviewFeedback());
        app.setOfferDetails(dynamo.getOfferDetails());
        app.setHrContactNumber(dynamo.getHrContactNumber());
        app.setHrEmail(dynamo.getHrEmail());

        if (dynamo.getAssignedRecruiterEmail() != null) {
            app.setAssignedRecruiter(userRepository.findByEmail(dynamo.getAssignedRecruiterEmail()).orElse(null));
        }
        if (dynamo.getInterviewerEmail() != null) {
            app.setInterviewer(userRepository.findByEmail(dynamo.getInterviewerEmail()).orElse(null));
        }
        if (dynamo.getAppliedAt() != null) {
            app.setAppliedAt(LocalDateTime.parse(dynamo.getAppliedAt()));
        }
        if (dynamo.getUpdatedAt() != null) {
            app.setUpdatedAt(LocalDateTime.parse(dynamo.getUpdatedAt()));
        }
        
        if (dynamo.getCandidateEmail() != null) {
            userRepository.findByEmail(dynamo.getCandidateEmail()).ifPresent(app::setCandidate);
        }
        if (dynamo.getResumeDocumentId() != null) {
            documentRepository.findById(dynamo.getResumeDocumentId()).ifPresent(app::setResume);
        }

        return app;
    }

    private JobApplicationDynamo mapToDynamo(JobApplication app) {
        if (app == null) return null;
        JobApplicationDynamo dynamo = new JobApplicationDynamo();
        dynamo.setId(app.getId());
        dynamo.setJobId(app.getJobId());
        
        if (app.getStatus() != null) {
            dynamo.setStatus(app.getStatus().name());
        }
        dynamo.setMatchScore(app.getMatchScore());
        dynamo.setCandidateScore(app.getCandidateScore());
        dynamo.setAiAnalysisJson(app.getAiAnalysisJson());
        dynamo.setRecruiterComments(app.getRecruiterComments());
        dynamo.setHrDecision(app.getHrDecision());
        dynamo.setInterviewDate(app.getInterviewDate());
        dynamo.setInterviewTime(app.getInterviewTime());
        dynamo.setInterviewLink(app.getInterviewLink());
        dynamo.setInterviewFeedback(app.getInterviewFeedback());
        dynamo.setOfferDetails(app.getOfferDetails());
        dynamo.setHrContactNumber(app.getHrContactNumber());
        dynamo.setHrEmail(app.getHrEmail());

        if (app.getAssignedRecruiter() != null) {
            dynamo.setAssignedRecruiterEmail(app.getAssignedRecruiter().getEmail());
        }
        if (app.getInterviewer() != null) {
            dynamo.setInterviewerEmail(app.getInterviewer().getEmail());
        }
        if (app.getAppliedAt() != null) {
            dynamo.setAppliedAt(app.getAppliedAt().toString());
        }
        if (app.getUpdatedAt() != null) {
            dynamo.setUpdatedAt(app.getUpdatedAt().toString());
        }
        if (app.getCandidate() != null) {
            dynamo.setCandidateEmail(app.getCandidate().getEmail());
        }
        if (app.getResume() != null) {
            dynamo.setResumeDocumentId(app.getResume().getId());
        }
        return dynamo;
    }

    @Override
    public Optional<JobApplication> findById(Long id) {
        try {
            JobApplicationDynamo dynamo = table.getItem(Key.builder().partitionValue(id).build());
            return Optional.ofNullable(mapToJobApplication(dynamo));
        } catch (Exception e) {
            System.err.println("Error finding JobApplication by id: " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<JobApplication> findByJobId(Long jobId) {
        List<JobApplication> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                try {
                    if (jobId.equals(item.getJobId())) {
                        list.add(mapToJobApplication(item));
                    }
                } catch (Exception ex) {
                    System.err.println("Skipping bad job application: " + ex.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing JobApplications by job id: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<JobApplication> findByCandidate(User candidate) {
        List<JobApplication> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                try {
                    if (candidate.getEmail().equals(item.getCandidateEmail())) {
                        list.add(mapToJobApplication(item));
                    }
                } catch (Exception ex) {
                    System.err.println("Skipping bad job application: " + ex.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing JobApplications by candidate: " + e.getMessage());
        }
        return list;
    }

    @Override
    public JobApplication save(JobApplication application) {
        if (application.getId() == null) {
            application.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            application.setAppliedAt(LocalDateTime.now());
        }
        application.setUpdatedAt(LocalDateTime.now());
        JobApplicationDynamo dynamo = mapToDynamo(application);
        try {
            table.putItem(dynamo);
        } catch (Exception e) {
            System.err.println("Error saving JobApplication: " + e.getMessage());
        }
        return application;
    }

    @Override
    public List<JobApplication> findAll() {
        List<JobApplication> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                try {
                    list.add(mapToJobApplication(item));
                } catch (Exception ex) {
                    System.err.println("Skipping bad job application: " + ex.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Error listing all JobApplications: " + e.getMessage());
        }
        return list;
    }
}
