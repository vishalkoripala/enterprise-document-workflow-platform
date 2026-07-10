package com.enterprise.workflow.controller;

import com.enterprise.workflow.dto.JobApplicationResponse;
import com.enterprise.workflow.dto.WorkflowTaskResponse;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.service.UserService;
import com.enterprise.workflow.service.WorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    private final WorkflowService workflowService;
    private final UserService userService;

    public WorkflowController(WorkflowService workflowService, UserService userService) {
        this.workflowService = workflowService;
        this.userService = userService;
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<WorkflowTaskResponse>> getMyTasks(
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        return ResponseEntity.ok(workflowService.getTasksForUser(user, status));
    }

    @PostMapping("/recruiter/{appId}")
    public ResponseEntity<JobApplicationResponse> recruiterDecision(
            @PathVariable Long appId,
            @RequestBody Map<String, String> payload,
            @AuthenticationPrincipal UserDetails userDetails) {
        User recruiter = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(workflowService.submitRecruiterDecision(appId, payload.get("action"), payload.get("comments"), recruiter));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/hr/applications")
    public ResponseEntity<List<JobApplicationResponse>> getPendingHrApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        User hr = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(workflowService.getPendingHrApplications(hr));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/hr/{appId}")
    public ResponseEntity<JobApplicationResponse> hrDecision(
            @PathVariable Long appId,
            @RequestBody Map<String, String> payload,
            @AuthenticationPrincipal UserDetails userDetails) {
        User hr = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(workflowService.submitHrDecision(appId, payload, hr));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/interview/{appId}")
    public ResponseEntity<JobApplicationResponse> interviewFeedback(
            @PathVariable Long appId,
            @RequestBody Map<String, String> payload,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(workflowService.submitInterviewFeedback(appId, payload.get("feedback"), user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/candidate/{appId}")
    public ResponseEntity<JobApplicationResponse> candidateDecision(
            @PathVariable Long appId,
            @RequestBody Map<String, String> payload,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        try {
            return ResponseEntity.ok(workflowService.submitCandidateDecision(appId, payload.get("action"), user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
