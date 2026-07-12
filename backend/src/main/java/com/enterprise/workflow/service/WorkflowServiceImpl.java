package com.enterprise.workflow.service;

import com.enterprise.workflow.dto.JobApplicationResponse;
import com.enterprise.workflow.dto.WorkflowTaskResponse;
import com.enterprise.workflow.model.*;
import com.enterprise.workflow.repository.JobApplicationRepository;
import com.enterprise.workflow.repository.UserRepository;
import com.enterprise.workflow.repository.WorkflowTaskRepository;
import com.enterprise.workflow.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowTaskRepository taskRepository;
    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final JobService jobService; // to reuse mapping
    private final AuditLogRepository auditLogRepository;

    public WorkflowServiceImpl(WorkflowTaskRepository taskRepository, JobApplicationRepository applicationRepository, UserRepository userRepository, NotificationService notificationService, JobService jobService, AuditLogRepository auditLogRepository) {
        this.taskRepository = taskRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.jobService = jobService;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public List<WorkflowTaskResponse> getTasksForUser(User user, String status) {
        if (status == null || status.trim().isEmpty()) {
            return taskRepository.findByAssignedTo(user).stream()
                    .map(this::mapToTaskResponse)
                    .collect(Collectors.toList());
        }
        return taskRepository.findByAssignedToAndStatus(user, status).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<JobApplicationResponse> getPendingHrApplications(User hr) {
        if (hr.getRole() != Role.ADMIN) throw new IllegalArgumentException("Only HR Admin can access this");
        return applicationRepository.findAll().stream()
                .filter(app -> app.getStatus() == JobApplicationStatus.HR_REVIEW || 
                               app.getStatus() == JobApplicationStatus.UNDER_REVIEW ||
                               app.getStatus() == JobApplicationStatus.RECRUITER_REVIEW)
                .map(app -> jobService.getApplicationById(app.getId(), hr))
                .collect(Collectors.toList());
    }

    @Override
    public JobApplicationResponse submitRecruiterDecision(Long applicationId, String action, String comments, User recruiter) {
        if (recruiter.getRole() != Role.REVIEWER) throw new IllegalArgumentException("Only recruiters can submit this decision");
        
        JobApplication app = applicationRepository.findById(applicationId).orElseThrow();
        if (app.getAssignedRecruiter() == null || !app.getAssignedRecruiter().getEmail().equals(recruiter.getEmail())) {
            throw new IllegalArgumentException("Not assigned to you");
        }

        app.setRecruiterComments(comments);
        
        String notifTitle = "";
        String notifMsg = "";

        switch (action.toUpperCase()) {
            case "APPROVE":
                app.setStatus(JobApplicationStatus.HR_REVIEW);
                notifTitle = "Application Approved by Recruiter";
                notifMsg = "Your application has moved to HR Review.";
                
                // Complete current task
                completeTask(app, recruiter, "RECRUITER_REVIEW");
                
                // Create HR Task
                List<User> hrUsers = userRepository.findByRole(Role.ADMIN);
                if (!hrUsers.isEmpty()) {
                    User hrAssigned = hrUsers.get(0);
                    createTask("HR_DECISION", hrAssigned, app);
                    notificationService.sendNotification(hrAssigned, "New HR Review", "Application needs HR Decision: " + app.getCandidate().getFullName());
                }
                break;
            case "REJECT":
                app.setStatus(JobApplicationStatus.REJECTED);
                notifTitle = "Application Update";
                notifMsg = "Unfortunately, we are moving forward with other candidates.";
                completeTask(app, recruiter, "RECRUITER_REVIEW");
                break;
            case "INTERVIEW":
                app.setStatus(JobApplicationStatus.INTERVIEWING);
                notifTitle = "Interview Requested";
                notifMsg = "A recruiter has requested an interview for your application.";
                break;
            case "MORE_INFO":
                app.setStatus(JobApplicationStatus.MORE_INFO_REQUESTED);
                notifTitle = "More Information Requested";
                notifMsg = "A recruiter needs more information regarding your application.";
                break;
            default:
                throw new IllegalArgumentException("Invalid action");
        }

        applicationRepository.save(app);
        notificationService.sendNotification(app.getCandidate(), notifTitle, notifMsg);
        
        JobApplicationResponse res = new JobApplicationResponse();
        res.setId(app.getId());
        res.setStatus(app.getStatus().name());
        return res;
    }

    @Override
    public JobApplicationResponse submitHrDecision(Long applicationId, java.util.Map<String, String> payload, User hr) {
        if (hr.getRole() != Role.ADMIN) throw new IllegalArgumentException("Only HR can submit this decision");
        
        JobApplication app = applicationRepository.findById(applicationId).orElseThrow();
        String action = payload.get("action");
        app.setHrDecision(action.toUpperCase());
        
        String notifTitle = "";
        String notifMsg = "";

        switch (action.toUpperCase()) {
            case "ACCEPT":
                app.setStatus(JobApplicationStatus.SHORTLISTED);
                app.setInterviewTime(payload.get("interviewTime"));
                app.setHrContactNumber(payload.get("hrContactNumber"));
                app.setHrEmail(payload.get("hrEmail"));

                notifTitle = "Congratulations! You are Shortlisted";
                notifMsg = String.format(
                    "Dear %s,\n\n" +
                    "Congratulations! You have been shortlisted for the role.\n\n" +
                    "Interview Time: %s\n" +
                    "HR WhatsApp: %s\n" +
                    "HR Email: %s\n\n" +
                    "Best of luck!\n",
                    app.getCandidate().getFullName(),
                    app.getInterviewTime(),
                    app.getHrContactNumber(),
                    app.getHrEmail()
                );
                
                auditLogRepository.save(new AuditLog(app.getResume(), "CANDIDATE_SHORTLISTED", "Candidate shortlisted for role by HR: " + hr.getFullName(), hr));
                completeTask(app, hr, "HR_DECISION");
                break;
            case "REJECT":
                app.setStatus(JobApplicationStatus.REJECTED);
                notifTitle = "Application Update";
                notifMsg = "Unfortunately, we are moving forward with other candidates at this time.";
                
                auditLogRepository.save(new AuditLog(app.getResume(), "CANDIDATE_REJECTED", "Candidate rejected by HR: " + hr.getFullName(), hr));
                completeTask(app, hr, "HR_DECISION");
                break;
            default:
                throw new IllegalArgumentException("Invalid action");
        }

        applicationRepository.save(app);
        
        User notificationTarget = app.getCandidate();
        if (app.getAiAnalysisJson() != null) {
            try {
                java.util.Map<String, Object> analysis = new com.fasterxml.jackson.databind.ObjectMapper().readValue(app.getAiAnalysisJson(), java.util.Map.class);
                if (analysis.get("email") != null && !((String)analysis.get("email")).isEmpty()) {
                    String aiEmail = (String) analysis.get("email");
                    if (aiEmail.contains("@")) {
                        notificationTarget = new User();
                        notificationTarget.setId(app.getCandidate().getId());
                        notificationTarget.setFullName(app.getCandidate().getFullName());
                        notificationTarget.setEmail(aiEmail);
                    }
                }
            } catch (Exception ignored) {}
        }
        
        notificationService.sendNotification(notificationTarget, notifTitle, notifMsg);
        
        return jobService.getApplicationById(applicationId, hr);
    }

    @Override
    public JobApplicationResponse submitInterviewFeedback(Long applicationId, String feedback, User interviewer) {
        JobApplication app = applicationRepository.findById(applicationId).orElseThrow();
        if (app.getInterviewer() == null || !app.getInterviewer().getId().equals(interviewer.getId())) {
            throw new IllegalArgumentException("You are not the assigned interviewer");
        }
        
        app.setInterviewFeedback(feedback);
        app.setStatus(JobApplicationStatus.UNDER_REVIEW);
        
        completeTask(app, interviewer, "INTERVIEW_FEEDBACK");
        
        applicationRepository.save(app);
        JobApplicationResponse res = new JobApplicationResponse();
        res.setId(app.getId());
        res.setStatus(app.getStatus().name());
        return res;
    }

    @Override
    public JobApplicationResponse submitCandidateDecision(Long applicationId, String action, User candidate) {
        JobApplication app = applicationRepository.findById(applicationId).orElseThrow();
        if (app.getCandidate() == null || !app.getCandidate().getId().equals(candidate.getId())) {
            throw new IllegalArgumentException("Not your application");
        }
        if (app.getStatus() != JobApplicationStatus.OFFERED) {
            throw new IllegalArgumentException("Application is not in OFFERED state");
        }

        if ("ACCEPT_OFFER".equalsIgnoreCase(action)) {
            app.setStatus(JobApplicationStatus.HIRED);
            notificationService.sendNotification(candidate, "Offer Accepted", "Welcome to the team!");
        } else if ("REJECT_OFFER".equalsIgnoreCase(action)) {
            app.setStatus(JobApplicationStatus.REJECTED);
            notificationService.sendNotification(candidate, "Offer Rejected", "We are sorry to see you go.");
        } else {
            throw new IllegalArgumentException("Invalid action");
        }

        applicationRepository.save(app);
        JobApplicationResponse res = new JobApplicationResponse();
        res.setId(app.getId());
        res.setStatus(app.getStatus().name());
        return res;
    }

    private void completeTask(JobApplication app, User user, String type) {
        taskRepository.findByJobApplicationId(app.getId()).stream()
            .filter(t -> t.getType().equals(type) && "PENDING".equals(t.getStatus()))
            .findFirst()
            .ifPresent(t -> {
                t.setStatus("COMPLETED");
                t.setCompletedAt(LocalDateTime.now());
                taskRepository.save(t);
            });
    }

    private void createTask(String type, User assignedTo, JobApplication app) {
        WorkflowTask t = new WorkflowTask();
        t.setType(type);
        t.setStatus("PENDING");
        t.setAssignedTo(assignedTo);
        t.setJobApplication(app);
        taskRepository.save(t);
    }

    private WorkflowTaskResponse mapToTaskResponse(WorkflowTask task) {
        WorkflowTaskResponse res = new WorkflowTaskResponse();
        res.setId(task.getId());
        res.setType(task.getType());
        res.setStatus(task.getStatus());
        if (task.getAssignedTo() != null) res.setAssignedToName(task.getAssignedTo().getFullName());
        res.setCreatedAt(task.getCreatedAt());
        res.setCompletedAt(task.getCompletedAt());
        if (task.getJobApplication() != null) {
            res.setJobApplication(jobService.getApplicationById(task.getJobApplication().getId(), task.getAssignedTo()));
        }
        return res;
    }
}
