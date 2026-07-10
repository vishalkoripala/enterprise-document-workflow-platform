package com.enterprise.workflow.service;

import com.enterprise.workflow.dto.JobApplicationResponse;
import com.enterprise.workflow.dto.WorkflowTaskResponse;
import com.enterprise.workflow.model.User;

import java.util.List;

public interface WorkflowService {
    List<WorkflowTaskResponse> getTasksForUser(User user, String status);
    JobApplicationResponse submitRecruiterDecision(Long applicationId, String action, String comments, User recruiter);
    JobApplicationResponse submitHrDecision(Long applicationId, java.util.Map<String, String> payload, User hr);
    List<JobApplicationResponse> getPendingHrApplications(User hr);
    JobApplicationResponse submitInterviewFeedback(Long applicationId, String feedback, User interviewer);
    JobApplicationResponse submitCandidateDecision(Long applicationId, String action, User candidate);
}
