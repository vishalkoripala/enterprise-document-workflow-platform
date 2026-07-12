package com.enterprise.workflow.service;

import com.enterprise.workflow.dto.DocumentResponse;
import com.enterprise.workflow.dto.JobApplicationResponse;
import com.enterprise.workflow.dto.JobRequest;
import com.enterprise.workflow.dto.JobResponse;
import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.Job;
import com.enterprise.workflow.model.JobApplication;
import com.enterprise.workflow.model.JobApplicationStatus;
import com.enterprise.workflow.model.JobStatus;
import com.enterprise.workflow.model.Role;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.repository.JobApplicationRepository;
import com.enterprise.workflow.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

@Service
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final DocumentService documentService;
    private final AiRecruitmentService aiRecruitmentService;

    public JobServiceImpl(JobRepository jobRepository, JobApplicationRepository applicationRepository, DocumentService documentService, AiRecruitmentService aiRecruitmentService) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.documentService = documentService;
        this.aiRecruitmentService = aiRecruitmentService;
    }

    private void requireAdminOrReviewer(User user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.REVIEWER) {
            throw new IllegalArgumentException("Only admins or reviewers can perform this action");
        }
    }

    private void requireAdmin(User user) {
        if (user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only admins can perform this action");
        }
    }

    private JobResponse mapToJobResponse(Job job) {
        JobResponse response = new JobResponse();
        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setDepartment(job.getDepartment());
        response.setEmploymentType(job.getEmploymentType());
        response.setExperienceRequired(job.getExperienceRequired());
        response.setLocation(job.getLocation());
        response.setSalaryRange(job.getSalaryRange());
        response.setRequiredSkills(job.getRequiredSkills());
        response.setPreferredSkills(job.getPreferredSkills());
        response.setDescription(job.getDescription());
        response.setResponsibilities(job.getResponsibilities());
        response.setStatus(job.getStatus() != null ? job.getStatus().name() : null);
        response.setCreatedAt(job.getCreatedAt());
        response.setUpdatedAt(job.getUpdatedAt());
        return response;
    }

    private JobApplicationResponse mapToApplicationResponse(JobApplication app) {
        JobApplicationResponse response = new JobApplicationResponse();
        response.setId(app.getId());
        response.setJobId(app.getJobId());
        Job job = jobRepository.findById(app.getJobId()).orElse(null);
        if (job != null) {
            response.setJobTitle(job.getTitle());
            response.setJobHrContactNumber(job.getHrContactNumber());
            response.setJobHrEmail(job.getHrEmail());
            response.setJobInterviewTime(job.getInterviewTime());
        }
        if (app.getCandidate() != null) {
            response.setCandidateName(app.getCandidate().getFullName());
        }
        if (app.getResume() != null) {
            DocumentResponse docResponse = new DocumentResponse();
            docResponse.setId(app.getResume().getId());
            docResponse.setTitle(app.getResume().getTitle());
            docResponse.setFileType(app.getResume().getFileType());
            docResponse.setFileSize(app.getResume().getFileSize());
            response.setResume(docResponse);
        }
        response.setStatus(app.getStatus() != null ? app.getStatus().name() : null);
        response.setMatchScore(app.getMatchScore());
        response.setCandidateScore(app.getCandidateScore());
        response.setAiAnalysisJson(app.getAiAnalysisJson());
        response.setRecruiterComments(app.getRecruiterComments());
        response.setHrDecision(app.getHrDecision());
        if (app.getAssignedRecruiter() != null) {
            response.setAssignedRecruiterUsername(app.getAssignedRecruiter().getFullName());
        }
        
        response.setInterviewDate(app.getInterviewDate());
        response.setInterviewTime(app.getInterviewTime());
        response.setInterviewLink(app.getInterviewLink());
        response.setInterviewFeedback(app.getInterviewFeedback());
        if (app.getInterviewer() != null) {
            response.setInterviewerUsername(app.getInterviewer().getFullName());
        }
        response.setOfferDetails(app.getOfferDetails());
        response.setHrContactNumber(app.getHrContactNumber());
        response.setHrEmail(app.getHrEmail());
        response.setAppliedAt(app.getAppliedAt());
        response.setUpdatedAt(app.getUpdatedAt());
        return response;
    }

    @Override
    public JobResponse createJob(JobRequest request, User admin) {
        requireAdmin(admin);
        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDepartment(request.getDepartment());
        job.setEmploymentType(request.getEmploymentType());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setLocation(request.getLocation());
        job.setSalaryRange(request.getSalaryRange());
        job.setRequiredSkills(request.getRequiredSkills());
        job.setPreferredSkills(request.getPreferredSkills());
        job.setDescription(request.getDescription());
        job.setResponsibilities(request.getResponsibilities());
        job.setHrContactNumber(request.getHrContactNumber());
        job.setHrEmail(request.getHrEmail());
        job.setInterviewTime(request.getInterviewTime());
        job.setStatus(JobStatus.OPEN);
        
        return mapToJobResponse(jobRepository.save(job));
    }

    @Override
    public JobResponse updateJob(Long id, JobRequest request, User admin) {
        requireAdmin(admin);
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        
        job.setTitle(request.getTitle());
        job.setDepartment(request.getDepartment());
        job.setEmploymentType(request.getEmploymentType());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setLocation(request.getLocation());
        job.setSalaryRange(request.getSalaryRange());
        job.setRequiredSkills(request.getRequiredSkills());
        job.setPreferredSkills(request.getPreferredSkills());
        job.setDescription(request.getDescription());
        job.setResponsibilities(request.getResponsibilities());
        job.setHrContactNumber(request.getHrContactNumber());
        job.setHrEmail(request.getHrEmail());
        job.setInterviewTime(request.getInterviewTime());
        
        return mapToJobResponse(jobRepository.save(job));
    }

    @Override
    public void deleteJob(Long id, User admin) {
        requireAdmin(admin);
        jobRepository.deleteById(id);
    }

    @Override
    public JobResponse closeJob(Long id, User admin) {
        requireAdmin(admin);
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        job.setStatus(JobStatus.CLOSED);
        return mapToJobResponse(jobRepository.save(job));
    }

    @Override
    public JobResponse reopenJob(Long id, User admin) {
        requireAdmin(admin);
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        job.setStatus(JobStatus.OPEN);
        return mapToJobResponse(jobRepository.save(job));
    }

    @Override
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(this::mapToJobResponse)
                .collect(Collectors.toList());
    }

    @Override
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        return mapToJobResponse(job);
    }

    @Override
    public JobApplicationResponse applyForJob(Long jobId, MultipartFile resumeFile, User candidate) throws IOException {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        
        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException("Cannot apply to a closed job");
        }
        
        byte[] fileBytes = resumeFile.getBytes();

        DocumentResponse docResp = documentService.uploadDocument(resumeFile, candidate);
        // Map back to document
        Document resume = new Document();
        resume.setId(docResp.getId());
        resume.setTitle(docResp.getTitle());
        resume.setFileType(docResp.getFileType());
        resume.setFileSize(docResp.getFileSize());

        JobApplication app = new JobApplication();
        app.setJobId(jobId);
        app.setCandidate(candidate);
        app.setResume(resume);
        app.setStatus(JobApplicationStatus.APPLIED);
        
        // Extract text synchronously so AI can process it immediately
        String extractedText = "";
        try {
            if (resumeFile.getOriginalFilename() != null && resumeFile.getOriginalFilename().toUpperCase().endsWith(".PDF")) {
                try (PDDocument pdDoc = PDDocument.load(fileBytes)) {
                    if (!pdDoc.isEncrypted()) {
                        PDFTextStripper stripper = new PDFTextStripper();
                        extractedText = stripper.getText(pdDoc);
                    }
                }
            } else {
                extractedText = new String(fileBytes, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            System.err.println("Failed to synchronously extract text: " + e.getMessage());
        }
        resume.setExtractedText(extractedText);
        
        JobApplication savedApp = applicationRepository.save(app);
        aiRecruitmentService.processApplicationAsync(savedApp, job, resume);
        
        return mapToApplicationResponse(savedApp);
    }

    @Override
    public List<JobApplicationResponse> getApplicationsForJob(Long jobId, User admin) {
        requireAdmin(admin);
        return applicationRepository.findByJobId(jobId).stream()
                .map(this::mapToApplicationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public JobApplicationResponse getApplicationById(Long appId, User admin) {
        requireAdminOrReviewer(admin);
        JobApplication app = applicationRepository.findById(appId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        return mapToApplicationResponse(app);
    }

    @Override
    public List<JobApplicationResponse> getCandidateApplications(User candidate) {
        return applicationRepository.findByCandidate(candidate).stream()
                .map(this::mapToApplicationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<JobApplicationResponse> getAllApplications(User admin) {
        requireAdmin(admin);
        return applicationRepository.findAll().stream()
                .map(this::mapToApplicationResponse)
                .collect(Collectors.toList());
    }
}
