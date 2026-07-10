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
        long openJobs = allJobs.stream().filter(j -> j.getStatus() == JobStatus.OPEN).count();
        long closedJobs = allJobs.stream().filter(j -> j.getStatus() == JobStatus.CLOSED).count();

        long totalApps = allApps.size();
        
        long pendingReviews = allApps.stream().filter(a -> 
            a.getStatus() == JobApplicationStatus.AI_ANALYSIS || 
            a.getStatus() == JobApplicationStatus.RECRUITER_REVIEW || 
            a.getStatus() == JobApplicationStatus.HR_REVIEW ||
            a.getStatus() == JobApplicationStatus.UNDER_REVIEW ||
            a.getStatus() == JobApplicationStatus.MORE_INFO_REQUESTED
        ).count();
        
        long approved = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.OFFERED || a.getStatus() == JobApplicationStatus.HIRED).count();
        long rejected = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.REJECTED).count();
        long interviews = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.INTERVIEWING).count();

        double avgCandidateScore = allApps.stream().filter(a -> a.getCandidateScore() != null).mapToDouble(JobApplication::getCandidateScore).average().orElse(0.0);
        double avgMatchScore = allApps.stream().filter(a -> a.getMatchScore() != null).mapToDouble(JobApplication::getMatchScore).average().orElse(0.0);

        // Calculate average hiring time (difference between HIRED updateAt and appliedAt, approx)
        double totalHiringTimeDays = 0;
        long hiredCount = 0;
        for (JobApplication app : allApps) {
            if (app.getStatus() == JobApplicationStatus.HIRED && app.getUpdatedAt() != null && app.getAppliedAt() != null) {
                totalHiringTimeDays += Duration.between(app.getAppliedAt(), app.getUpdatedAt()).toDays();
                hiredCount++;
            }
        }
        double avgHiringTime = hiredCount > 0 ? totalHiringTimeDays / hiredCount : 0.0;

        // Calculate Top Skills
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Long> skillCounts = new HashMap<>();
        for (JobApplication app : allApps) {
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
        }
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

        // 1. Applications Per Job
        List<Map<String, Object>> appsPerJob = new ArrayList<>();
        Map<Long, Long> appCounts = allApps.stream().filter(a -> a.getJobId() != null).collect(Collectors.groupingBy(a -> a.getJobId(), Collectors.counting()));
        for (Job job : allJobs) {
            Map<String, Object> item = new HashMap<>();
            // Truncate title for chart readability
            String rawTitle = job.getTitle() != null ? job.getTitle() : "Untitled Job";
            String title = rawTitle.length() > 15 ? rawTitle.substring(0, 15) + "..." : rawTitle;
            item.put("name", title);
            item.put("applications", appCounts.getOrDefault(job.getId(), 0L));
            appsPerJob.add(item);
        }

        // 2. Candidate Score Distribution
        int[] bins = new int[5]; // 0-20, 20-40, 40-60, 60-80, 80-100
        for (JobApplication app : allApps) {
            if (app.getCandidateScore() != null) {
                double score = app.getCandidateScore();
                if (score <= 20) bins[0]++;
                else if (score <= 40) bins[1]++;
                else if (score <= 60) bins[2]++;
                else if (score <= 80) bins[3]++;
                else bins[4]++;
            }
        }
        List<Map<String, Object>> scoreDist = new ArrayList<>();
        String[] labels = {"0-20", "21-40", "41-60", "61-80", "81-100"};
        for (int i = 0; i < 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("range", labels[i]);
            item.put("count", bins[i]);
            scoreDist.add(item);
        }

        // 3. Recruiter Performance (Approvals/Rejections)
        List<User> recruiters = userRepository.findByRole(Role.REVIEWER);
        List<Map<String, Object>> recruiterPerf = new ArrayList<>();
        for (User rev : recruiters) {
            long totalAssigned = allApps.stream().filter(a -> a.getAssignedRecruiter() != null && a.getAssignedRecruiter().getId().equals(rev.getId())).count();
            long approved = allApps.stream().filter(a -> a.getAssignedRecruiter() != null && a.getAssignedRecruiter().getId().equals(rev.getId()) && (a.getStatus() == JobApplicationStatus.HR_REVIEW || a.getStatus() == JobApplicationStatus.HIRED || a.getStatus() == JobApplicationStatus.OFFERED)).count();
            
            Map<String, Object> item = new HashMap<>();
            item.put("name", rev.getFullName());
            item.put("Total Assigned", totalAssigned);
            item.put("Approved to HR", approved);
            recruiterPerf.add(item);
        }

        // 4. Hiring Funnel
        long applied = allApps.size();
        long reviewed = allApps.stream().filter(a -> a.getStatus() != JobApplicationStatus.APPLIED && a.getStatus() != JobApplicationStatus.AI_ANALYSIS).count();
        long interviewed = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.INTERVIEWING || a.getStatus() == JobApplicationStatus.HR_REVIEW || a.getStatus() == JobApplicationStatus.OFFERED || a.getStatus() == JobApplicationStatus.HIRED).count();
        long offered = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.OFFERED || a.getStatus() == JobApplicationStatus.HIRED).count();
        long hired = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.HIRED).count();

        List<Map<String, Object>> funnel = new ArrayList<>();
        funnel.add(Map.of("stage", "Applied", "count", applied));
        funnel.add(Map.of("stage", "Reviewed", "count", reviewed));
        funnel.add(Map.of("stage", "Interviewed", "count", interviewed));
        funnel.add(Map.of("stage", "Offered", "count", offered));
        funnel.add(Map.of("stage", "Hired", "count", hired));

        // 5. Job Status
        long open = allJobs.stream().filter(j -> j.getStatus() == JobStatus.OPEN).count();
        long closed = allJobs.stream().filter(j -> j.getStatus() == JobStatus.CLOSED).count();
        long draft = allJobs.stream().filter(j -> j.getStatus() == JobStatus.DRAFT).count();
        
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
                candidateScores.add(scoreMap);

                Map<String, Object> prMap = new HashMap<>();
                prMap.put("title", app.getCandidate().getFullName() + " Resume");
                prMap.put("type", "RESUME");
                prMap.put("durationSeconds", 1.5);
                prMap.put("status", "CLASSIFIED");
                prMap.put("applicationId", String.valueOf(app.getId()));
                if (app.getResume() != null) {
                    prMap.put("documentId", String.valueOf(app.getResume().getId()));
                }
                processingResults.add(prMap);
            }

            if (app.getAiAnalysisJson() != null) {
                try {
                    Map<String, Object> analysis = new ObjectMapper().readValue(app.getAiAnalysisJson(), Map.class);
                    List<String> skills = (List<String>) analysis.get("skills");
                    if (skills != null) {
                        for (String s : skills) {
                            skillCounts.put(s, skillCounts.getOrDefault(s, 0L) + 1);
                        }
                    }
                } catch (Exception ignored) {}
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
        
        long approved = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.HR_REVIEW || a.getStatus() == JobApplicationStatus.OFFERED || a.getStatus() == JobApplicationStatus.HIRED).count();
        long rejected = allApps.stream().filter(a -> a.getStatus() == JobApplicationStatus.REJECTED).count();
        summary.put("approvalRate", allApps.isEmpty() ? 0 : Math.round((approved * 100.0) / allApps.size()));
        summary.put("rejectionRate", allApps.isEmpty() ? 0 : Math.round((rejected * 100.0) / allApps.size()));
        
        res.setResumeSummary(summary);
        res.setProcessingResults(processingResults);
        return res;
    }
}
