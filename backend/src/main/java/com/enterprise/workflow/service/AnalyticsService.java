package com.enterprise.workflow.service;

import com.enterprise.workflow.dto.AnalyticsSummary;
import com.enterprise.workflow.dto.ChartDataResponse;
import com.enterprise.workflow.model.*;
import com.enterprise.workflow.repository.JobApplicationRepository;
import com.enterprise.workflow.repository.JobRepository;
import com.enterprise.workflow.repository.UserRepository;
import com.enterprise.workflow.repository.WorkflowTaskRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import com.enterprise.workflow.dto.AiDashboardResponse;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final WorkflowTaskRepository taskRepository;

    public AnalyticsService(JobRepository jobRepository, JobApplicationRepository applicationRepository, UserRepository userRepository, WorkflowTaskRepository taskRepository) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    public AnalyticsSummary getSummary(User user) {
        List<Job> allJobs = jobRepository.findAll();
        List<JobApplication> allApps = applicationRepository.findAll();

        long totalJobs = allJobs.size();
        long openJobs = 0;
        long closedJobs = 0;
        for (Job j : allJobs) {
            if (j.getStatus() == JobStatus.OPEN) openJobs++;
            else if (j.getStatus() == JobStatus.CLOSED) closedJobs++;
        }

        long totalApps = allApps.size();
        long pendingReviews = 0;
        long approved = 0;
        long rejected = 0;
        long interviews = 0;

        double sumCandidateScore = 0;
        long countCandidateScore = 0;
        double sumMatchScore = 0;
        long countMatchScore = 0;

        double totalHiringTimeDays = 0;
        long hiredCount = 0;

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Long> skillCounts = new HashMap<>();

        for (JobApplication a : allApps) {
            JobApplicationStatus s = a.getStatus();
            if (s == JobApplicationStatus.AI_ANALYSIS || s == JobApplicationStatus.RECRUITER_REVIEW || 
                s == JobApplicationStatus.HR_REVIEW || s == JobApplicationStatus.UNDER_REVIEW || 
                s == JobApplicationStatus.MORE_INFO_REQUESTED) {
                pendingReviews++;
            } else if (s == JobApplicationStatus.OFFERED || s == JobApplicationStatus.HIRED) {
                approved++;
            } else if (s == JobApplicationStatus.REJECTED) {
                rejected++;
            } else if (s == JobApplicationStatus.INTERVIEWING) {
                interviews++;
            }

            if (a.getCandidateScore() != null) {
                sumCandidateScore += a.getCandidateScore();
                countCandidateScore++;
            }
            if (a.getMatchScore() != null) {
                sumMatchScore += a.getMatchScore();
                countMatchScore++;
            }

            if (s == JobApplicationStatus.HIRED && a.getUpdatedAt() != null && a.getAppliedAt() != null) {
                totalHiringTimeDays += Duration.between(a.getAppliedAt(), a.getUpdatedAt()).toDays();
                hiredCount++;
            }

            if (a.getAiAnalysisJson() != null) {
                try {
                    Map<String, Object> analysis = mapper.readValue(a.getAiAnalysisJson(), Map.class);
                    List<String> skills = (List<String>) analysis.get("skills");
                    if (skills != null) {
                        for (String sk : skills) {
                            skillCounts.put(sk, skillCounts.getOrDefault(sk, 0L) + 1);
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        double avgCandidateScore = countCandidateScore > 0 ? sumCandidateScore / countCandidateScore : 0.0;
        double avgMatchScore = countMatchScore > 0 ? sumMatchScore / countMatchScore : 0.0;
        double avgHiringTime = hiredCount > 0 ? totalHiringTimeDays / hiredCount : 0.0;

        List<String> topSkills = skillCounts.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        AnalyticsSummary summary = new AnalyticsSummary();
        summary.setTotalJobs(totalJobs);
        summary.setOpenJobs(openJobs);
        summary.setClosedJobs(closedJobs);
        summary.setTotalApplications(totalApps);
        summary.setPendingReviews(pendingReviews);
        summary.setApproved(approved);
        summary.setRejected(rejected);
        summary.setInterviews(interviews);
        summary.setAvgCandidateScore(Math.round(avgCandidateScore * 10) / 10.0);
        summary.setAvgMatchScore(Math.round(avgMatchScore * 10) / 10.0);
        summary.setAvgHiringTimeDays(Math.round(avgHiringTime * 10) / 10.0);
        summary.setTopSkills(topSkills);

        return summary;
    }

    public ChartDataResponse getChartData(User user) {
        List<Job> allJobs = jobRepository.findAll();
        List<JobApplication> allApps = applicationRepository.findAll();

        Map<Long, Long> appCounts = new HashMap<>();
        int[] bins = new int[5]; // 0-20, 20-40, 40-60, 60-80, 80-100
        
        Map<Long, Long> recruiterTotalAssigned = new HashMap<>();
        Map<Long, Long> recruiterApproved = new HashMap<>();

        long applied = 0, reviewed = 0, interviewed = 0, offered = 0, hired = 0;

        for (JobApplication app : allApps) {
            if (app.getJobId() != null) {
                appCounts.put(app.getJobId(), appCounts.getOrDefault(app.getJobId(), 0L) + 1);
            }
            
            if (app.getCandidateScore() != null) {
                double score = app.getCandidateScore();
                if (score <= 20) bins[0]++;
                else if (score <= 40) bins[1]++;
                else if (score <= 60) bins[2]++;
                else if (score <= 80) bins[3]++;
                else bins[4]++;
            }
            
            if (app.getAssignedRecruiter() != null) {
                Long rId = app.getAssignedRecruiter().getId();
                recruiterTotalAssigned.put(rId, recruiterTotalAssigned.getOrDefault(rId, 0L) + 1);
                if (app.getStatus() == JobApplicationStatus.HR_REVIEW || app.getStatus() == JobApplicationStatus.HIRED || app.getStatus() == JobApplicationStatus.OFFERED) {
                    recruiterApproved.put(rId, recruiterApproved.getOrDefault(rId, 0L) + 1);
                }
            }
            
            JobApplicationStatus s = app.getStatus();
            applied++;
            if (s != JobApplicationStatus.APPLIED && s != JobApplicationStatus.AI_ANALYSIS) reviewed++;
            if (s == JobApplicationStatus.INTERVIEWING || s == JobApplicationStatus.HR_REVIEW || s == JobApplicationStatus.OFFERED || s == JobApplicationStatus.HIRED) interviewed++;
            if (s == JobApplicationStatus.OFFERED || s == JobApplicationStatus.HIRED) offered++;
            if (s == JobApplicationStatus.HIRED) hired++;
        }

        List<Map<String, Object>> appsPerJob = new ArrayList<>();
        for (Job job : allJobs) {
            Map<String, Object> item = new HashMap<>();
            String rawTitle = job.getTitle() != null ? job.getTitle() : "Untitled Job";
            String title = rawTitle.length() > 15 ? rawTitle.substring(0, 15) + "..." : rawTitle;
            item.put("name", title);
            item.put("applications", appCounts.getOrDefault(job.getId(), 0L));
            appsPerJob.add(item);
        }

        List<Map<String, Object>> scoreDist = new ArrayList<>();
        String[] labels = {"0-20", "21-40", "41-60", "61-80", "81-100"};
        for (int i = 0; i < 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("range", labels[i]);
            item.put("count", bins[i]);
            scoreDist.add(item);
        }

        List<User> recruiters = userRepository.findByRole(Role.REVIEWER);
        List<Map<String, Object>> recruiterPerf = new ArrayList<>();
        for (User rev : recruiters) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", rev.getFullName());
            item.put("Total Assigned", recruiterTotalAssigned.getOrDefault(rev.getId(), 0L));
            item.put("Approved to HR", recruiterApproved.getOrDefault(rev.getId(), 0L));
            recruiterPerf.add(item);
        }

        List<Map<String, Object>> funnel = new ArrayList<>();
        funnel.add(Map.of("stage", "Applied", "count", applied));
        funnel.add(Map.of("stage", "Reviewed", "count", reviewed));
        funnel.add(Map.of("stage", "Interviewed", "count", interviewed));
        funnel.add(Map.of("stage", "Offered", "count", offered));
        funnel.add(Map.of("stage", "Hired", "count", hired));

        long open = 0, closed = 0, draft = 0;
        for (Job j : allJobs) {
            if (j.getStatus() == JobStatus.OPEN) open++;
            else if (j.getStatus() == JobStatus.CLOSED) closed++;
            else if (j.getStatus() == JobStatus.DRAFT) draft++;
        }
        
        List<Map<String, Object>> jobStatusDist = new ArrayList<>();
        if (open > 0) jobStatusDist.add(Map.of("name", "Open", "value", open));
        if (closed > 0) jobStatusDist.add(Map.of("name", "Closed", "value", closed));
        if (draft > 0) jobStatusDist.add(Map.of("name", "Draft", "value", draft));

        ChartDataResponse response = new ChartDataResponse();
        response.setAppsPerJob(appsPerJob);
        response.setCandidateScoreDist(scoreDist);
        response.setRecruiterPerformance(recruiterPerf);
        response.setHiringFunnel(funnel);
        response.setJobStatusDist(jobStatusDist);

        return response;
    }

    public AiDashboardResponse getAiDashboardData() {
        List<JobApplication> allApps = applicationRepository.findAll();
        
        List<Map<String, Object>> candidateScores = new ArrayList<>();
        List<Map<String, Object>> processingResults = new ArrayList<>();
        Map<String, Long> skillCounts = new HashMap<>();

        long strongHires = 0, hires = 0, interviews = 0;
        long approved = 0, rejected = 0;
        ObjectMapper mapper = new ObjectMapper();

        for (JobApplication app : allApps) {
            if (app.getCandidateScore() != null && app.getCandidate() != null) {
                String rec = "Interview";
                if (app.getCandidateScore() >= 85) { rec = "Strong Hire"; strongHires++; }
                else if (app.getCandidateScore() >= 70) { rec = "Hire"; hires++; }
                else { interviews++; }

                Map<String, Object> scoreMap = new HashMap<>();
                scoreMap.put("name", app.getCandidate().getFullName());
                scoreMap.put("score", app.getCandidateScore());
                scoreMap.put("recommendation", rec);
                
                String extractedEmail = app.getCandidate().getEmail();
                if (app.getAiAnalysisJson() != null) {
                    try {
                        Map<String, Object> analysis = mapper.readValue(app.getAiAnalysisJson(), Map.class);
                        if (analysis.get("email") != null && !((String)analysis.get("email")).isEmpty()) {
                            String aiEmail = (String) analysis.get("email");
                            if (aiEmail.contains("@")) {
                                extractedEmail = aiEmail;
                            }
                        }
                    } catch (Exception ignored) {}
                }
                scoreMap.put("email", extractedEmail);
                candidateScores.add(scoreMap);

                Map<String, Object> prMap = new HashMap<>();
                prMap.put("title", app.getCandidate().getFullName() + " Resume");
                prMap.put("type", "RESUME");
                prMap.put("durationSeconds", 1.5);
                prMap.put("status", "CLASSIFIED");
                prMap.put("applicationId", String.valueOf(app.getId()));
                prMap.put("email", extractedEmail);
                if (app.getResume() != null) {
                    prMap.put("documentId", String.valueOf(app.getResume().getId()));
                }
                processingResults.add(prMap);
            }

            if (app.getAiAnalysisJson() != null) {
                try {
                    Map<String, Object> analysis = mapper.readValue(app.getAiAnalysisJson(), Map.class);
                    List<String> skills = (List<String>) analysis.get("skills");
                    if (skills != null) {
                        for (String s : skills) {
                            skillCounts.put(s, skillCounts.getOrDefault(s, 0L) + 1);
                        }
                    }
                } catch (Exception ignored) {}
            }
            
            if (app.getStatus() == JobApplicationStatus.HR_REVIEW || app.getStatus() == JobApplicationStatus.OFFERED || app.getStatus() == JobApplicationStatus.HIRED) {
                approved++;
            } else if (app.getStatus() == JobApplicationStatus.REJECTED) {
                rejected++;
            }
        }

        List<Map<String, Object>> skillDist = skillCounts.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("value", e.getValue());
                    return m;
                })
                .collect(Collectors.toList());

        AiDashboardResponse res = new AiDashboardResponse();
        res.setCandidateScores(candidateScores);
        res.setSkillDistribution(skillDist);
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalResumes", allApps.size());
        summary.put("strongHires", strongHires);
        summary.put("hires", hires);
        summary.put("interviews", interviews);
        
        summary.put("approvalRate", allApps.isEmpty() ? 0 : Math.round((approved * 100.0) / allApps.size()));
        summary.put("rejectionRate", allApps.isEmpty() ? 0 : Math.round((rejected * 100.0) / allApps.size()));
        
        res.setResumeSummary(summary);
        res.setProcessingResults(processingResults);
        return res;
    }
}
