package com.enterprise.workflow.controller;

import com.enterprise.workflow.dto.JobApplicationResponse;
import com.enterprise.workflow.dto.JobRequest;
import com.enterprise.workflow.dto.JobResponse;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.service.JobService;
import com.enterprise.workflow.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final UserService userService;

    public JobController(JobService jobService, UserService userService) {
        this.jobService = jobService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestBody JobRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.createJob(request, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @RequestBody JobRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.updateJob(id, request, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            jobService.deleteJob(id, admin);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<JobResponse> closeJob(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.closeJob(id, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/reopen")
    public ResponseEntity<JobResponse> reopenJob(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.reopenJob(id, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(jobService.getJobById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/apply")
    public ResponseEntity<JobApplicationResponse> applyForJob(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile resumeFile,
            @AuthenticationPrincipal UserDetails userDetails) {
        User candidate = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.applyForJob(id, resumeFile, candidate));
        } catch (IOException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}/applications")
    public ResponseEntity<List<JobApplicationResponse>> getApplicationsForJob(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.getApplicationsForJob(id, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/applications/{appId}")
    public ResponseEntity<JobApplicationResponse> getApplicationById(
            @PathVariable Long appId,
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.getApplicationById(appId, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/applications/me")
    public ResponseEntity<List<JobApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        User candidate = userService.findByEmail(userDetails.getUsername());
        return ResponseEntity.ok(jobService.getCandidateApplications(candidate));
    }

    @GetMapping("/applications/all")
    public ResponseEntity<List<JobApplicationResponse>> getAllApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(jobService.getAllApplications(admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
