package com.enterprise.workflow.service;

import com.enterprise.workflow.model.AuditLog;
import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.Job;
import com.enterprise.workflow.model.JobApplication;
import com.enterprise.workflow.repository.AuditLogRepository;
import com.enterprise.workflow.repository.JobApplicationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.io.File;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.enterprise.workflow.model.JobApplicationStatus;
import com.enterprise.workflow.model.Role;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.WorkflowTask;
import com.enterprise.workflow.repository.UserRepository;
import com.enterprise.workflow.repository.WorkflowTaskRepository;

@Service
public class AiRecruitmentService {

    private final JobApplicationRepository applicationRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final WorkflowTaskRepository taskRepository;
    private final NotificationService notificationService;

    public AiRecruitmentService(JobApplicationRepository applicationRepository, AuditLogRepository auditLogRepository, UserRepository userRepository, WorkflowTaskRepository taskRepository, NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
    }

    public void processApplicationAsync(JobApplication app, Job job, Document resume) {
        CompletableFuture.runAsync(() -> {
            try {
                processApplication(app, job, resume);
            } catch (Exception e) {
                System.err.println("Error processing AI recruitment: " + e.getMessage());
            }
        });
    }

    private void processApplication(JobApplication app, Job job, Document resume) {
        String prompt = buildPrompt(job, resume.getExtractedText());
        String rawResponse = callGeminiApi(prompt, resume);
        
        if (rawResponse != null) {
            String json = cleanGeminiJsonResponse(rawResponse);
            app.setAiAnalysisJson(json);
            
            // Try to extract scores directly to fields for sorting/filtering
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<?, ?> parsed = mapper.readValue(json, Map.class);
                
                if (parsed.containsKey("matchPercentage")) {
                    app.setMatchScore(Double.parseDouble(parsed.get("matchPercentage").toString()));
                }
                if (parsed.containsKey("candidateScore")) {
                    app.setCandidateScore(Double.parseDouble(parsed.get("candidateScore").toString()));
                }
                
                // Auto-assign Recruiter
                List<User> recruiters = userRepository.findByRole(Role.REVIEWER);
                if (!recruiters.isEmpty()) {
                    // Simple assignment: first recruiter. (Could be expanded to workload-based)
                    User assigned = recruiters.get(0);
                    app.setAssignedRecruiter(assigned);
                    app.setStatus(JobApplicationStatus.RECRUITER_REVIEW);
                    
                    WorkflowTask task = new WorkflowTask();
                    task.setType("RECRUITER_REVIEW");
                    task.setStatus("PENDING");
                    task.setAssignedTo(assigned);
                    task.setJobApplication(app);
                    taskRepository.save(task);
                    
                    notificationService.sendNotification(assigned, "New Application Assigned", "You have been assigned to review " + app.getCandidate().getFullName() + "'s application for " + job.getTitle());
                } else {
                    app.setStatus(JobApplicationStatus.AI_ANALYSIS); // fallback
                }
                
                applicationRepository.save(app);
                
                notificationService.sendNotification(app.getCandidate(), "AI Analysis Complete", "Your application for " + job.getTitle() + " has been processed and is under review.");
                auditLogRepository.save(new AuditLog(resume, "AI_ANALYSIS_COMPLETE", "AI recruitment analysis completed successfully.", null));
            } catch (Exception e) {
                System.err.println("Error parsing AI JSON output: " + e.getMessage());
                auditLogRepository.save(new AuditLog(resume, "AI_ANALYSIS_ERROR", "Failed to parse JSON output: " + e.getMessage(), null));
            }
        }
    }

    private String buildPrompt(Job job, String resumeText) {
        return "You are an expert technical AI Recruiter. You are provided with a Job Description and a Candidate's Resume text. " +
               "You must analyze the candidate against the job requirements and return your output STRICTLY as a valid JSON object. " +
               "Do not wrap the JSON in markdown code blocks like ```json. Return ONLY the raw JSON object starting with { and ending with }.\n\n" +
               "The JSON MUST have the exact following keys:\n" +
               "{\n" +
               "  \"name\": \"Candidate Name\",\n" +
               "  \"email\": \"Candidate Email\",\n" +
               "  \"phone\": \"Candidate Phone\",\n" +
               "  \"skills\": [\"Skill1\", \"Skill2\"],\n" +
               "  \"experience\": [\"Exp 1\", \"Exp 2\"],\n" +
               "  \"education\": [\"Edu 1\", \"Edu 2\"],\n" +
               "  \"certifications\": [\"Cert 1\", \"Cert 2\"],\n" +
               "  \"projects\": [\"Proj 1\", \"Proj 2\"],\n" +
               "  \"professionalSummary\": \"2-3 sentences summarizing professional background\",\n" +
               "  \"technicalSummary\": \"1-2 sentences summarizing tech stack\",\n" +
               "  \"candidateHighlights\": \"Key highlights why they stand out\",\n" +
               "  \"matchingSkills\": [\"Matching Skill 1\", \"Matching Skill 2\"],\n" +
               "  \"missingSkills\": [\"Missing Skill 1\", \"Missing Skill 2\"],\n" +
               "  \"matchPercentage\": 85,\n" +
               "  \"candidateScore\": 92,\n" +
               "  \"recommendation\": \"Highly Recommended\" // MUST be one of: Highly Recommended, Recommended, Average, Not Recommended\n" +
               "}\n\n" +
               "Job Title: " + job.getTitle() + "\n" +
               "Required Skills: " + job.getRequiredSkills() + "\n" +
               "Preferred Skills: " + job.getPreferredSkills() + "\n" +
               "Experience Required: " + job.getExperienceRequired() + "\n" +
               "Job Description: " + job.getDescription() + "\n\n" +
               "Resume Text:\n" + resumeText;
    }

    private String cleanGeminiJsonResponse(String text) {
        if (text == null) return "{}";
        String cleaned = text.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }

    private String loadEnvVar(String key) {
        try {
            File envFile = new File(".env");
            if (envFile.exists()) {
                List<String> lines = Files.readAllLines(envFile.toPath());
                for (String line : lines) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("#") || trimmed.isEmpty()) continue;
                    int index = trimmed.indexOf("=");
                    if (index > 0) {
                        String k = trimmed.substring(0, index).trim();
                        String v = trimmed.substring(index + 1).trim();
                        if (k.equals(key)) {
                            if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) v = v.substring(1, v.length() - 1);
                            if (v.startsWith("'") && v.endsWith("'") && v.length() >= 2) v = v.substring(1, v.length() - 1);
                            return v;
                        }
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }
        String sysEnv = System.getenv(key);
        if (sysEnv != null) return sysEnv;
        return System.getProperty(key);
    }

    private String callGeminiApi(String prompt, Document doc) {
        String apiKey = loadEnvVar("GEMINI_API_KEY");
        String modelName = loadEnvVar("GEMINI_MODEL");
        if (modelName == null || modelName.isEmpty()) modelName = "gemini-1.5-flash";

        if (apiKey == null || apiKey.isEmpty() || "YOUR_GEMINI_API_KEY".equals(apiKey)) {
            System.err.println("Gemini API key is not configured.");
            return null;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":generateContent?key=" + apiKey;

            String escapedPrompt = prompt
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");

            String requestBody = "{\"contents\": [{\"parts\": [{\"text\": \"" + escapedPrompt + "\"}]}]}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                Map<?, ?> root = mapper.readValue(response.body(), Map.class);
                List<?> candidates = (List<?>) root.get("candidates");
                if (candidates != null && !candidates.isEmpty()) {
                    Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
                    Map<?, ?> content = (Map<?, ?>) candidate.get("content");
                    if (content != null) {
                        List<?> parts = (List<?>) content.get("parts");
                        if (parts != null && !parts.isEmpty()) {
                            Map<?, ?> part = (Map<?, ?>) parts.get(0);
                            String responseText = (String) part.get("text");
                            if (responseText != null) return responseText.trim();
                        }
                    }
                }
            } else {
                System.err.println("Gemini API call failed with status: " + response.statusCode());
            }
        } catch (Exception e) {
            System.err.println("Error calling Gemini API: " + e.getMessage());
        }
        return null;
    }
}
