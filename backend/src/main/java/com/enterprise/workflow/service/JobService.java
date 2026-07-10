package com.enterprise.workflow.service;

import com.enterprise.workflow.dto.JobApplicationResponse;
import com.enterprise.workflow.dto.JobRequest;
import com.enterprise.workflow.dto.JobResponse;
import com.enterprise.workflow.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface JobService {
    
    // Job Management
    JobResponse createJob(JobRequest request, User admin);
    JobResponse updateJob(Long id, JobRequest request, User admin);
    void deleteJob(Long id, User admin);
    JobResponse closeJob(Long id, User admin);
    JobResponse reopenJob(Long id, User admin);
    
    // Viewing Jobs
    List<JobResponse> getAllJobs();
    JobResponse getJobById(Long id);
    
    // Applications
    JobApplicationResponse applyForJob(Long jobId, MultipartFile resumeFile, User candidate) throws IOException;
    List<JobApplicationResponse> getApplicationsForJob(Long jobId, User admin);
    JobApplicationResponse getApplicationById(Long appId, User admin);
    List<JobApplicationResponse> getCandidateApplications(User candidate);
    List<JobApplicationResponse> getAllApplications(User admin);
}
